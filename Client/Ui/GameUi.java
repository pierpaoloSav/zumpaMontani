package Client.Ui;

import Model.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.*;

public class GameUi extends JPanel {
    // Constants
    private static final int MAX_PLAYERS = 30;
    private static final int MARGIN = 25;
    private static final int BUTTON_WIDTH = 110;
    private static final int BUTTON_HEIGHT = 40;
    private static final int BUTTON_GAP = 12;
    private static final int BUTTON_MARGIN = 20;

    // Players
    private final List<PlayerUi> players = new ArrayList<>();

    // Table
    private final Ellipse2D.Double tableEllipse =
        new Ellipse2D.Double();
    private final Color tableColor =
        new Color(35, 100, 75);
    private final Color borderColor =
        new Color(210, 180, 110);
    private final CardTexture deckRappresentation = new CardTexture("000");

    // Inputs
    private final JButton stayButton = new JButton("Stai");
    private final JButton changeButton = new JButton("Cambia");

    public GameUi() {
        // Layout
        setLayout(null);
        setBackground(new Color(22, 24, 32));
        setOpaque(true);

        // Inputs
        setupActionButton(stayButton, new Color(200, 40, 40));
        setupActionButton(changeButton, new Color(40, 90, 200));

        add(stayButton);
        add(changeButton);
        add(deckRappresentation);
    }

    private void setupActionButton(JButton button, Color color) {
        // Button layout
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
    }

    public JButton getStayButton() {
        return stayButton;
    }

    public JButton getChangeButton() {
        return changeButton;
    }

    // Only one data updates all the table
    public void setGameData(GameData gameData) {
        if (gameData == null) {
            throw new IllegalArgumentException(
                "GameData cannot be null"
            );
        }

        clearPlayers();

        if (gameData.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                "Maximum 30 players allowed"
            );
        }

        for (int i = 0; i < gameData.size(); i++) {
            PlayerData data = gameData.getPlayer(i);

            PlayerUi player = new PlayerUi(
                data.getNick(),
                data.isDealer(),
                data.getLives(),
                data.isMyTurn(),
                data.getCard()
            );

            addPlayer(player);
        }

        revalidate();
        repaint();
    }

    // Handle players
    public void addPlayer(PlayerUi player) {

        if (player == null) {
            throw new IllegalArgumentException(
                "Player cannot be null"
            );
        }

        if (players.size() >= MAX_PLAYERS) {
            throw new IllegalStateException(
                "Maximum 30 players reached"
            );
        }

        if (players.contains(player)) {
            return;
        }

        players.add(player);
        add(player);

        // Upscale players based on the number of players 
        //TODO verificare e aggiustare condizioni
        if (players.size() < 4) {
            for (PlayerUi p : players) {
                p.setUpScale(2);
            }
        } else if (players.size() < 10) {
            for (PlayerUi p : players) {
                p.setUpScale(1.5);
            }
        } else if (players.size() < 20) {
            for (PlayerUi p : players) {
                p.setUpScale(1.2);
            }
        }

        revalidate();
        repaint();
    }

    public void removePlayer(PlayerUi player) {

        if (players.remove(player)) {
            remove(player);
            revalidate();
            repaint();
        }
    }

    public void clearPlayers() {
        players.clear();
        removeAll();

        // removeAll() also removes the action buttons: put them back
        add(stayButton);
        add(changeButton);

        revalidate();
        repaint();
    }

    public List<PlayerUi> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public int getPlayerCount() {
        return players.size();
    }

    public void setPlayerCard(int index, String cardCode) {
        players.get(index).setCardCode(cardCode);
        repaint();
    }

    public void setPlayerTurn(int index) {
        for (int i = 0; i < players.size(); i++) {
            players.get(i).setMyTurn(i == index);
        }
    }

    @Override
    public void doLayout() {

        int width = getWidth();
        int height = getHeight();

        if (width <= 0 || height <= 0) {
            return;
        }

        // Action buttons, bottom right
        int buttonY = height - BUTTON_MARGIN - BUTTON_HEIGHT;
        int changeX = width - BUTTON_MARGIN - BUTTON_WIDTH;
        int stayX = changeX - BUTTON_GAP - BUTTON_WIDTH;

        stayButton.setBounds(stayX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);
        changeButton.setBounds(changeX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);

        double centerX = width / 2.0;
        double centerY = height / 2.0;

        // Deck
        int cardWidth = 60;
        int cardHeight = 86;
        deckRappresentation.setBounds(
            (int) Math.round(centerX - cardWidth / 2.0),
            (int) Math.round(centerY - cardHeight / 2.0),
            cardWidth,
            cardHeight
        );

        // Find the largest PlayerUi dimensions
        int maxWidth = 0;
        int maxHeight = 0;

        for (PlayerUi player : players) {
            Dimension size = player.getPreferredSize();

            maxWidth = Math.max(maxWidth, size.width);
            maxHeight = Math.max(maxHeight, size.height);
        }

        // Calculate safe ellipse radius //TODO rifare da capo a mano o capire cosa fa
        double radiusX = Math.max(
            0,
            width / 2.0 - maxWidth / 2.0 - MARGIN
        );

        double radiusY = Math.max(
            0,
            height / 2.0 - maxHeight / 2.0 - MARGIN
        );

        tableEllipse.setFrame(
            centerX - radiusX,
            centerY - radiusY,
            radiusX * 2,
            radiusY * 2
        );

        int count = players.size();

        if (count == 0) {
            return;
        }

        double startAngle = -Math.PI / 2.0;
        double angleStep = 2.0 * Math.PI / count;

        for (int i = 0; i < count; i++) {

            double angle = startAngle + i * angleStep;

            // Position on the ellipse
            double pointX =
                centerX + radiusX * Math.cos(angle);

            double pointY =
                centerY + radiusY * Math.sin(angle);

            PlayerUi player = players.get(i);

            Dimension size = player.getPreferredSize();

            // Center the complete PlayerUi on the ellipse
            int x = (int) Math.round(pointX - size.width / 2.0);
            int y = (int) Math.round(pointY - size.height / 2.0);

            player.setBounds(
                x,
                y,
                size.width,
                size.height
            );
        }
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Table
        g2.setColor(tableColor);
        g2.fill(tableEllipse);

        // Outer border
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(4f));
        g2.draw(tableEllipse);

        // Inner border
        double inset = 12;

        Ellipse2D.Double inner = new Ellipse2D.Double(
            tableEllipse.x + inset,
            tableEllipse.y + inset,
            Math.max(0, tableEllipse.width - inset * 2),
            Math.max(0, tableEllipse.height - inset * 2)
        );

        g2.setColor(new Color(255, 255, 255, 40));
        g2.setStroke(new BasicStroke(1.5f));
        g2.draw(inner);

        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1100, 800);
    }
}