package Client.Controller;

import Client.App.LocalPlayerInfo;
import Client.Core.Client;
import Client.Ui.RoomUi;
import Shared.*;
import javax.swing.JOptionPane;

public class RoomController {
    private final Client model;
    private final RoomUi view;

    public RoomController(Client model, RoomUi view) {
        this.model = model;
        this.view = view;

        this.view.getCreateButton().addActionListener(e -> onCreate());
        this.view.getJoinButton().addActionListener(e -> onJoin());
    }
 
    private void onCreate() {
        try {
            RoomData roomData = new RoomData(
                view.getCreateNickname(),
                view.getCreateName(),
                view.getCreatePin(),
                view.getLives(),
                view.getMaxPlayers(),
                view.getMinPlayers(),
                view.getActionTimer(),
                view.getTimeoutKick()
            );

            LocalPlayerInfo.roomInfo = new RoomData(roomData); 
            model.sendCreateRoom(roomData);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onJoin() {
        try {
            JoinRoomData joinData = new JoinRoomData(
                view.getJoinName(),
                view.getJoinPin(),
                view.getJoinNickname()
            );

            model.sendJoinRoom(joinData);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }
}