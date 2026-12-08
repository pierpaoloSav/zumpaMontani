package Server.App;

import Shared.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * ServerThread class handles the communication with a single client
 * Exceptions regard only the communication and are not destructive for the server
 */
public class ServerThread extends Thread {
    // Connection variables
    private final Server handler;
    private final Socket client;
    private Room room;
    private boolean connected = true;

    // Streams
    private final ObjectOutputStream output;
    private final ObjectInputStream input;

    public ServerThread(Socket client, Server handler) throws Exception {
        this.handler = handler;
        this.client = client;
        this.room = null;

        // Streams
        this.output = new ObjectOutputStream(client.getOutputStream());
        this.input = new ObjectInputStream(client.getInputStream());
    }
    
    // Getters/Setters
    public boolean isConnected() {
        return connected;
    }

    public void setRoom(Room room) {
        this.room = room;
    }
    
    // Closing
    public void notifyClose() {
        // Notify the shutdown to the client (as protocol says)
        this.sendObject(Protocol.EXIT);    
    }
    
    public void close() {
        // Close
        try {
            client.close();
            connected = false;
        } catch (IOException e) {
            System.err.println("Error closing client comm:" + e.getMessage());
        }
    }
    
    
    // Protocol 
    private synchronized void sendObject(Object obj) {
        try {
            output.writeObject(obj);
            output.reset();
            output.flush();
        } catch (IOException e) {
            System.err.println("Error in the outout:"  + e.getMessage());
        }
    }

    public void notifyAdmin() {
        this.sendObject(Protocol.ADMIN);
        if (room != null) {
            RoomData toSend = new RoomData(room.getData());    
            this.sendObject(toSend);
        } else {
            this.sendObject(null);
        }
    }

    public void notifyGameStart() {
        this.sendObject(Protocol.GAME_START_SUCCESS);    
    }

    public void sendGameData(GameData data) {
        this.sendObject(Protocol.GAME_DATA_FLAG);
        this.sendObject(data);
    }

    public void sendWinner(String winner) {
        this.sendObject(Protocol.WINNER_FLAG);
        this.sendObject(winner);
    }

    @Override 
    public void run() {
        try {
            while (connected) {
                Object in = (Object)input.readObject();

                if (in instanceof String s) {
                    if (s.equals(Protocol.CREATE_ROOM_FLAG)) {
                        RoomData roomData = (RoomData) input.readObject();

                        // Create room
                        if (handler.createRoom(roomData)) { 
                            // Join it
                            String[] nickname = { roomData.getFirstAdminNickname() };
                            if (handler.joinRoom(this, roomData.getRoomName(), roomData.getPin(), nickname) == 0) { 
                                this.sendObject(Protocol.CREATE_ROOM_SUCCESS);
                                this.sendObject(nickname[0]);
                            }
                            else {
                                this.sendObject(Protocol.CREATE_ROOM_FAILED);
                            }
                        }
                        else {
                            this.sendObject(Protocol.CREATE_ROOM_FAILED);
                        }
                    }
                    if (s.equals(Protocol.JOIN_ROOM_FLAG)) {
                        JoinRoomData joinData = (JoinRoomData) input.readObject();
                        
                        // Join room
                        String[] nickname = { joinData.getPlayerName() };
                        int result = handler.joinRoom(this, joinData.getRoomName(), joinData.getRoomPin(), nickname);
                        if (result == 0) {
                            this.sendObject(Protocol.JOIN_ROOM_SUCCESS);
                            this.sendObject(nickname[0]);
                        }
                        else if (result == 1) {
                            this.sendObject(Protocol.JOIN_ROOM_FAILED_NAME);
                        }
                        else if (result == 2) {
                            this.sendObject(Protocol.JOIN_ROOM_FAILED_PIN);
                        }
                        else if (result == 3) {
                            this.sendObject(Protocol.JOIN_ROOM_FAILED_FULL);
                        }
                    }

                    if (s.equals(Protocol.GAME_START_FLAG)) {
                        // Start game
                        if (this.room.startGame(this)) {
                            this.sendObject(Protocol.GAME_START_SUCCESS);
                        }
                        else {
                            this.sendObject(Protocol.GAME_START_FAILED);
                        }
                    }

                    if (s.equals(Protocol.CHOICE_STAY)) {
                        this.room.setClientData(Boolean.FALSE);
                        synchronized (this) {
                            this.notifyAll();
                        }
                    }
                    if (s.equals(Protocol.CHOICE_CHANGE)) {
                        this.room.setClientData(Boolean.TRUE);
                        synchronized (this) {
                            this.notifyAll();
                        }
                    }
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Client disconnected: " + client.getInetAddress().getHostAddress() + " (" + e + ")");
        } catch (RuntimeException e) {
            System.err.println("Error handling client " + client.getInetAddress().getHostAddress() + ":");
            e.printStackTrace();
        } finally {
            try {
                handler.removeClient(this);
            } finally {
                this.close();
            }
        }   
    }
}
