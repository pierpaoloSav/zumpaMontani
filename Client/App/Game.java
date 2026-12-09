package Client.App;

import Client.Controller.GameController;
import Client.Controller.RoomController;
import Client.Core.Client;
import Client.Core.ClientListener;
import Client.Ui.*;
import Shared.*;
import java.awt.*;
import javax.swing.*;
import java.net.URL;

public class Game {
    public static void main(String[] args) {
        Client comm = new Client(ConnectionData.NAME, ConnectionData.PORT);

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Zumpa Motani");

            // Room creation/joining
            RoomUi room = new RoomUi();
            new RoomController(comm, room);

            // Game
            GameUi game = new GameUi();
            new GameController(comm, game);

            // Listen for room joining or data updates
            comm.setListener(new ClientListener() {
                @Override 
                public void onRoomCreationFailed() {
                    SwingUtilities.invokeLater(() -> room.roomCreationError());
                }

                @Override
                public void onRoomJoined() {
                    // Room created/joined: switch ui
                    SwingUtilities.invokeLater(() -> showGame(frame, game));
                }

                @Override
                public void onFailedJoinName() {
                    // Failed because of name of the room
                    SwingUtilities.invokeLater(() -> room.nameError());
                }

                @Override 
                public void onFailedJoinPin() {
                    // Failed because of wrong pin
                    SwingUtilities.invokeLater(() -> room.pinError());
                }

                @Override 
                public void onFailedJoinFullRoom() {
                    // Failed because the room is full
                    SwingUtilities.invokeLater(() -> room.tooManyPlayerError());
                }

                @Override 
                public void onFailedGameStart() {
                    SwingUtilities.invokeLater(() -> room.gameStartError());
                }

                @Override 
                public void onUpdateUi() {
                    // When something external changes the visibility of components
                    SwingUtilities.invokeLater(() -> game.updateVisibility());
                }

                @Override
                public void onGameData(GameData data) {
                    SwingUtilities.invokeLater(() -> game.setGameData(data));
                }

                @Override 
                public void onEndGame(String winner) {
                    SwingUtilities.invokeLater(() -> game.waitStart(winner));
                }
            });

            // Config window
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(room);
            frame.setSize(1600, 1000);
            frame.setMinimumSize(new Dimension(1200, 800));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            URL iconURL = Game.class.getResource("/Client/resources/icon.png");
            if (iconURL == null) {
                throw new RuntimeException("Icon not found");
            }
            frame.setIconImage(new ImageIcon(iconURL).getImage());
        });

        // Run communication
        comm.run();
    }

    // Change the Ui to the game
    private static void showGame(JFrame frame, GameUi game) {
        if (frame.getContentPane() != game) {
            frame.setContentPane(game);
            frame.revalidate();
            frame.repaint();
        }
    }
}