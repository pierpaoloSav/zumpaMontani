package Client;
import Model.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;

/**
 * Client class handles the communication with the server
 */
public class Client {
    // Connection variables
    private final String name;
    private final int port;
    private Socket client;

    // Streams
    private ObjectInputStream input;
    private ObjectOutputStream output;

    // The data received from the server and the listener to notify when data is received
    private GameData data;
    private volatile ClientListener listener;

    public Client(String name, int port) {
        this.name = name;
        this.port = port;
        this.client = null;

        this.data = null;
    }

    // Client handling
    public void connectClient() throws IOException {
        // TCP connection
        this.client = new Socket(name, port);
        System.err.println("Connected\n");

        // Streams
        this.input = new ObjectInputStream(client.getInputStream());
        this.output = new ObjectOutputStream(client.getOutputStream());
    }

    public void close() throws Exception {
        // Close
        client.close();
        output.close();
        input.close();
    }

    public GameData getGameData() {
        return this.data;
    }

    public void setListener(ClientListener listener) {
        this.listener = listener;
    }

    // To be called from an external input
    private synchronized void sendObject(Object obj) {
        try {
            output.writeObject(obj);
            output.reset();
            output.flush();
        } catch (IOException e) {
            System.err.println("Error in the outout:"  + e.getMessage());
        }
    }

    public void sendCreateRoom(RoomData roomData) {
        sendObject(Protocol.CREATE_ROOM_FLAG);
        sendObject(roomData);
    }

    public void sendStartGame() {
        sendObject(Protocol.GAME_START_FLAG);
    }

    public void sendJoinRoom(JoinRoomData joinRoomData) {
        sendObject(Protocol.JOIN_ROOM_FLAG);
        sendObject(joinRoomData);
    }

    public void stayChoiceSend() {
        sendObject(Protocol.CHOICE_STAY);
    }

    public void changeChoiceSend() {
        sendObject(Protocol.CHOICE_CHANGE);
    }

    public void run() {
        Scanner sc = new Scanner(System.in);
        try {
            connectClient();

            while (true) {
                try {
                    // Protocol response
                    Object message = input.readObject();

                    if (message instanceof String msg) {
                        if (msg.equals(Protocol.EXIT)) {
                            System.out.println("Server closed the connection");
                            break;
                        }

                        if (msg.equals(Protocol.CREATE_ROOM_SUCCESS)) {
                            System.out.println("Joined the room you created with success");

                            if (listener != null) {
                                listener.onRoomJoined();
                            }
                        }
                        if (msg.equals(Protocol.CREATE_ROOM_FAILED)) {
                            System.out.println("Error creating the room");
                        }
                        if (msg.equals(Protocol.JOIN_ROOM_SUCCESS)) {
                            System.out.println("Joined the room with success");

                            if (listener != null) {
                                listener.onRoomJoined();
                            }
                        }
                        if (msg.equals(Protocol.JOIN_ROOM_FAILED_NAME)) {
                            System.out.println("Error joining the room: room doesnt exist");

                            if (listener != null) {
                                listener.onFailedJoinName();
                            }
                        }
                        if (msg.equals(Protocol.JOIN_ROOM_FAILED_PIN)) {
                            System.out.println("Error joining the room: wrong pin");

                            if (listener != null) {
                                listener.onFailedJoinPin();
                            }
                        }

                        if (msg.equals(Protocol.GAME_START_SUCCESS)) {
                            System.out.println("Game started");    
                        }
                        if (msg.equals(Protocol.GAME_START_FAILED)) {
                            System.out.println("Failed to start the game");    
                        }

                        if (msg.equals(Protocol.GAME_DATA_FLAG)) {
                            data = (GameData)input.readObject();
                            System.out.println(data.toString());

                            if (listener != null) {
                                listener.onGameData(data);
                            }
                        }
                        if (msg.equals(Protocol.CHOICE_GET)) {
                            System.out.println("INSERISCI SCELTA: ");
                        }

                        if (msg.equals(Protocol.WINNER_FLAG)) {
                            Object data = (String)input.readObject();
                            System.out.println("VINCITORE: " + data);
                        }
                    }
                } catch (IOException e) {
                    System.err.println("Connection lost: " + e.getMessage());
                    break;
                } catch (ClassNotFoundException | ClassCastException e) {
                    System.err.println("Invalid message from server: " + e);
                }                
            }
        } catch (Exception e) {
            System.err.println("Error while connecting to server: " + e.getMessage());
        }
        finally {
            try {
                sc.close();
                close();
            } catch (Exception e) {
                System.err.println("Error while closing client: " + e.getMessage());
            }
        }
    }
}
