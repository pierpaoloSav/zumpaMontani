package Client.Ui;

import Model.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.*;

//TODO avvia partita lo vede solo l'admin
//TODO tutte le aggiunte grafiche scritte su carta da fare

public class GameUi extends JPanel {
    // Constants
    private static final int MAX_PLAYERS = 30;
    private static final int MARGIN = 25;
    private static final int BUTTON_WIDTH = 110;
    private static final int BUTTON_HEIGHT = 40;
    private static final int BUTTON_GAP = 12;
    private static final int BUTTON_MARGIN = 20;
    private static final int START_BUTTON_WIDTH = 160;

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
    private final JButton startButton = new JButton("AVVIA PARTITA");

    public GameUi() {
        // Layout
        setLayout(null);
        setBackground(new Color(22, 24, 32));
        setOpaque(true);

        // Inputs
        setupActionButton(stayButton, new Color(200, 40, 40));
        setupActionButton(changeButton, new Color(40, 90, 200));
        setupActionButton(startButton, new Color(35, 100, 75));

        add(stayButton);
        add(changeButton);
        add(startButton);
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

    public JButton getStartButton() {
        return startButton;
    }

    private double scaleFor(int n) {
        if (n <= 3)  return 1.8;
        if (n <= 6)  return 1.6;
        if (n <= 9)  return 1.4;
        if (n <= 12) return 1.2;
        if (n <= 15) return 1.0;
        if (n <= 20) return 0.8;
        if (n <= 25) return 0.65;
        return 0.55;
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

        //scaling
        double scale = scaleFor(players.size());
        for (PlayerUi p : players) {
            p.setUpScale(scale);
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
        for (PlayerUi player : players) {
            remove(player);
        }
        players.clear();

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
        // General dimensions
        int width = getWidth();
        int height = getHeight();

        if (width <= 0 || height <= 0) {
            return;
        }

        double centerX = width / 2.0;
        double centerY = height / 2.0;

        // Action buttons, bottom right
        int buttonY = height - BUTTON_MARGIN - BUTTON_HEIGHT;
        int changeX = width - BUTTON_MARGIN - BUTTON_WIDTH;
        int stayX = changeX - BUTTON_GAP - BUTTON_WIDTH;

        stayButton.setBounds(stayX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);
        changeButton.setBounds(changeX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);

        // Start button, bottom left
        startButton.setBounds(BUTTON_MARGIN, buttonY, START_BUTTON_WIDTH, BUTTON_HEIGHT);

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

        // Position the table
        double axisX = Math.max(
            0,
            width / 2.0 - maxWidth / 2.0 - MARGIN
        );
        double axisY = Math.max(
            0,
            height / 2.0 - maxHeight / 2.0 - MARGIN
        );
        tableEllipse.setFrame(
            centerX - axisX,
            centerY - axisY,
            axisX * 2,
            axisY * 2
        );

        // Position players on table 
        if (players.size() == 0) {
            return;
        }

        //calc aproximation of perimeter
        double p = Math.PI * (3 * (axisX + axisY) - Math.sqrt((3 * axisX + axisY) * (axisX + 3 * axisY)));
        //get distance between players
        double distance = p / players.size();

        //first point
        double aX = centerX + axisX;
        double aY = centerY;
        Dimension size0 = players.get(0).getPreferredSize();
        players.get(0).setBounds(
            (int) Math.round(aX - size0.width / 2.0),
            (int) Math.round(aY - size0.height / 2.0),
            size0.width,
            size0.height
        );

        //calculate the rest of the points
        double t = 0.001; 
        for (int i = 1; i < players.size(); i++) {
            double newX = aX;
            double newY = aY;
            double arc = 0;

            //find the point
            while (arc < distance) {
                double oldX = newX;
                double oldY = newY;

                //calc new point in function of t: newX(t), newY(t)
                newX = centerX + axisX * Math.cos(t);
                newY = centerY + axisY * Math.sin(t);

                //add infinitesimal lenght to arc
                arc += Math.hypot(newX - oldX, newY - oldY);

                //infinitesimal increment 
                t += 0.001; 
            }

            //position player based on the center of the PlayerUi
            Dimension size = players.get(i).getPreferredSize();
            players.get(i).setBounds(
                (int) Math.round(newX - size.width / 2.0),
                (int) Math.round(newY - size.height / 2.0),
                size.width,
                size.height
            );

            //update aX and aY
            aX = newX;
            aY = newY;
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