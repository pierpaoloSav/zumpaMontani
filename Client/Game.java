package Client;

import Client.Ui.*;
import Model.GameData;
import java.awt.*;
import javax.swing.*;

public class Game {
    public static void main(String[] args) {
        Client comm = new Client("localhost", 6060);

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
                public void onRoomJoined() {
                    // Room created/joined: switch ui
                    SwingUtilities.invokeLater(() -> showGame(frame, game));
                }

                @Override
                public void onFailedJoinName() {
                    SwingUtilities.invokeLater(() -> room.nameError());
                }

                @Override 
                public void onFailedJoinPin() {
                    SwingUtilities.invokeLater(() -> room.pinError());
                }

                @Override
                public void onGameData(GameData data) {
                    SwingUtilities.invokeLater(() -> {
                        game.setGameData(data);
                    });
                }
            });

            // Config window
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(room);
            frame.setSize(1600, 1000);
            frame.setMinimumSize(new Dimension(1200, 800));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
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