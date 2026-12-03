package Client;

import Client.Ui.*;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameController {
    private final Client model;
    private final GameUi view;

    //? come funziona?
    private final ExecutorService sender = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "client-sender");
        t.setDaemon(true);
        return t;
    });

    public GameController(Client model, GameUi view) {
        this.model = model;
        this.view = view;

        this.view.getStayButton().addActionListener(e -> onStay());
        this.view.getChangeButton().addActionListener(e -> onChange());
    }

    private void onStay() {
        sender.execute(() -> {
            try {
                model.stayChoiceSend();
            } catch (IOException ex) {
                System.err.println("Error sending stay: " + ex.getMessage());
            }
        });
    }

    private void onChange() {
        sender.execute(() -> {
            try {
                model.changeChoiceSend();
            } catch (IOException ex) {
                System.err.println("Error sending change: " + ex.getMessage());
            }
        });
    }
}