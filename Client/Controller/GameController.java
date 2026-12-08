package Client.Controller;

import Client.Core.Client;
import Client.Ui.*;

public class GameController {
    private final Client model;
    private final GameUi view;

    public GameController(Client model, GameUi view) {
        this.model = model;
        this.view = view;

        this.view.getStayButton().addActionListener(e -> this.model.stayChoiceSend());
        this.view.getChangeButton().addActionListener(e -> this.model.changeChoiceSend());
        this.view.getStartButton().addActionListener(e -> this.model.sendStartGame());
    }
}