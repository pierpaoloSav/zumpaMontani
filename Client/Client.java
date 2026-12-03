package Client;
import Model.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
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

    private GameData data;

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

    // To be called from an external input
    public void changeChoiceSend() throws IOException {
        output.writeObject(Protocol.CHOICE_CHANGE);
        output.flush();
    }

    public void stayChoiceSend() throws IOException {
        output.writeObject(Protocol.CHOICE_STAY);
        output.flush();
    }

    public void run() {
        Scanner sc = new Scanner(System.in);
        try {
            connectClient();

            Thread writing = new Thread() {
                @Override 
                public void run() {

                    //TODO room ui
                        while (true) {
                            // Protocol send
                            String in = sc.nextLine();

                            if (in.equals("0")) {
                                try {
                                    RoomData roomData = new RoomData("Room1", "12345", 3, 10, 2, 30, 3);
                                    
                                    output.writeObject("R01");
                                    output.writeObject(roomData);
                                    output.flush();
                                    output.writeObject("Saccu");
                                    output.flush();
                                } catch (IOException e) {
                                    System.err.println("Error in stream output: " + e.getMessage());
                                } catch (IllegalArgumentException e) {
                                    System.err.println("Invalid values in room data: " + e.getMessage());
                                }
                            }
                            else if (in.equals("1")) {
                                try {
                                    ArrayList<String> namePin = new ArrayList<>();
                                    namePin.add("Room1");
                                    namePin.add("12345");
                                    namePin.add("Pierpi133");
                                    
                                    output.writeObject("R02");
                                    output.writeObject(namePin);
                                } catch (IOException e) {
                                    System.err.println("Error in stream output: " + e.getMessage());
                                }
                            }
                            else {
                                try {
                                    output.writeObject(in);
                                } catch (IOException e) {
                                    System.err.println("Error in stream output: " + e.getMessage());
                                }
                            }
                        }
                    }
                };
                writing.start();
            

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
                        }
                        if (msg.equals(Protocol.CREATE_ROOM_FAILED)) {
                            System.out.println("Error creating the room");
                        }
                        if (msg.equals(Protocol.JOIN_ROOM_SUCCESS)) {
                            System.out.println("Joined the room with success");
                        }
                        if (msg.equals(Protocol.JOIN_ROOM_FAILED)) {
                            System.out.println("Error joining the room");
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
                        }
                        if (msg.equals(Protocol.CHOICE_GET)) {
                            System.out.println("INSERISCI SCELTA: ");
                        }

                        if (msg.equals(Protocol.WINNER_FLAG)) {
                            Object data = (String)input.readObject();
                            System.out.println("VINCITORE: " + data);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error in stream input: " + e.getMessage());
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
