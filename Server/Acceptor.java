package Server;

import Server.App.Server;

/**
 * Simple thread that handles the acception of new clients and passes them to the server
 */
public class Acceptor extends Thread {
    private final Server handler;

    private boolean running = true;

    public Acceptor(Server handler) {
        this.handler = handler;
    }

    @Override 
    public void interrupt() {
        this.running = false;
        super.interrupt();
    }

    @Override 
    public void run() {
        while (running) {
            try {
                handler.listenClient();
            } catch (Exception e) {
                System.out.println("Error while accepting client: " + e.getMessage());
            }
        }
    }
}
