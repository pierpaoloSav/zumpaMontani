package Client.Ui;

import Client.App.LocalPlayerInfo;
import Shared.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;


public class GameUi extends JPanel {
    // Constants
    private static final int MAX_PLAYERS = 30;
    private static final int MARGIN = 25;
    private static final int BUTTON_WIDTH = 160;
    private static final int BUTTON_HEIGHT = 56;
    private static final int BUTTON_GAP = 12;
    private static final int BUTTON_MARGIN = 20;
    private static final int BUTTON_ROW_OFFSET = 40; // distance of the buttons' vertical center from the bottom
    private static final int START_BUTTON_WIDTH = 300;
    private static final int START_BUTTON_HEIGHT = 80;
    private static final int WAIT_LABEL_OFFSET_Y = 80;

    // Players
    private final JLabel nicknameLabel = new JLabel();
    private final JLabel roomInfoLabel = new JLabel();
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

    // Waiting for the game to start
    private final JLabel waitLabel = new JLabel("Attendi che l'amministratore avvi la partita");
    
    // Winner of the last game
    private final JLabel winnerLabel = new JLabel();

    // End of the turn (nobody has the turn in the last game data)
    private final JLabel endTurnLabel = new JLabel("FINE TURNO");
    
    // Volatiles (modified from the listener)
    private volatile boolean waitingStart = true;
    private volatile String winner;
    private volatile boolean myTurn = false;
    private volatile boolean endTurn = false;

    // Button layout
    private void setupActionButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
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

    public GameUi() {
        // JPanel methods
        setLayout(null);
        setBackground(new Color(55, 60, 58));
        setOpaque(true);

        // Define Swing components
        setupActionButton(stayButton, new Color(200, 40, 40));
        setupActionButton(changeButton, new Color(40, 90, 200));
        setupActionButton(startButton, new Color(40, 90, 200));
        stayButton.setFont(stayButton.getFont().deriveFont(Font.BOLD, 20f));
        changeButton.setFont(changeButton.getFont().deriveFont(Font.BOLD, 20f));
        startButton.setFont(startButton.getFont().deriveFont(Font.BOLD, 24f));

        nicknameLabel.setForeground(Color.WHITE);
        nicknameLabel.setFont(nicknameLabel.getFont().deriveFont(Font.BOLD, 18f));

        roomInfoLabel.setForeground(Color.WHITE);
        roomInfoLabel.setFont(roomInfoLabel.getFont().deriveFont(Font.PLAIN, 12f));

        waitLabel.setForeground(Color.WHITE);
        waitLabel.setFont(waitLabel.getFont().deriveFont(Font.BOLD, 22f));
        waitLabel.setHorizontalAlignment(SwingConstants.CENTER);

        winnerLabel.setForeground(new Color(220, 40, 40));
        winnerLabel.setFont(winnerLabel.getFont().deriveFont(Font.BOLD, 28f));
        winnerLabel.setHorizontalAlignment(SwingConstants.CENTER);

        endTurnLabel.setForeground(new Color(22, 24, 32));
        endTurnLabel.setFont(endTurnLabel.getFont().deriveFont(Font.BOLD, 28f));
        endTurnLabel.setHorizontalAlignment(SwingConstants.CENTER);

        add(nicknameLabel);
        add(roomInfoLabel);
        add(waitLabel);
        add(winnerLabel);
        add(endTurnLabel);
        add(stayButton);
        add(changeButton);
        add(startButton);
        add(deckRappresentation);

        updateVisibility();
    }

    // Update components visibility
    // Called internal and external for particolar cases
    public void updateVisibility() {
        // When waiting for a new game
        startButton.setVisible(waitingStart && LocalPlayerInfo.admin);
        waitLabel.setVisible(waitingStart && !LocalPlayerInfo.admin);

        // Stay and change when is local player turn
        stayButton.setVisible(!waitingStart && myTurn);
        changeButton.setVisible(!waitingStart && myTurn);

        // Message when turn ends
        endTurnLabel.setVisible(!waitingStart && endTurn);

        // Only at the end of the game
        boolean showWinner = waitingStart && winner != null;
        winnerLabel.setVisible(showWinner);
        if (showWinner) {
            winnerLabel.setText("VINCITORE: " + winner);
        }
    }

    // To be called when a new game has to be started by the admin
    public void waitStart(String winner) {
        this.winner = winner;
        waitingStart = true;
        repaint();
    }

    // Only one data updates all the table
    public void setGameData(GameData gameData) {
        if (gameData == null) {
            throw new IllegalArgumentException(
                "GameData cannot be null"
            );
        }

        // The game is running: hide the start button and the waiting message
        waitingStart = false;

        clearPlayers();

        if (gameData.size() > MAX_PLAYERS) {
            throw new IllegalArgumentException(
                "Maximum 30 players allowed"
            );
        }

        boolean localTurn = false;
        boolean anyTurn = false;
        for (int i = 0; i < gameData.size(); i++) {
            PlayerData data = gameData.getPlayer(i);

            // Somebody has the turn
            if (data.isMyTurn()) {
                anyTurn = true;
            }

            // The turn is mine if the player with myTurn true is the local one
            if (data.isMyTurn() && data.getNick().equals(LocalPlayerInfo.nickname)) {
                localTurn = true;
            }

            PlayerUi player = new PlayerUi(
                data.getNick(),
                data.isDealer(),
                data.getLives(),
                data.isMyTurn(),
                data.isChoice(),
                data.getCard()
            );

            addPlayer(player);
        }
        myTurn = localTurn;
        endTurn = !anyTurn;
        updateVisibility();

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

    public void clearPlayers() {
        for (PlayerUi player : players) {
            remove(player);
        }
        players.clear();

        revalidate();
        repaint();
    }

    // Buttons references
    public JButton getStayButton() {
        return stayButton;
    }

    public JButton getChangeButton() {
        return changeButton;
    }

    public JButton getStartButton() {
        return startButton;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(1100, 800);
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

        // Action buttons, bottom center, side by side
        int buttonY = height - BUTTON_ROW_OFFSET - BUTTON_HEIGHT / 2;
        int stayX = (int) Math.round(centerX - BUTTON_GAP / 2.0 - BUTTON_WIDTH);
        int changeX = (int) Math.round(centerX + BUTTON_GAP / 2.0);

        stayButton.setBounds(stayX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);
        changeButton.setBounds(changeX, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT);

        // Start button, center
        startButton.setBounds(
            (int) Math.round(centerX - START_BUTTON_WIDTH / 2.0),
            (int) Math.round(centerY - START_BUTTON_HEIGHT / 2.0),
            START_BUTTON_WIDTH,
            START_BUTTON_HEIGHT
        );

        // Waiting message, center a bit lower
        Dimension waitSize = waitLabel.getPreferredSize();
        waitLabel.setBounds(
            (int) Math.round(centerX - waitSize.width / 2.0),
            (int) Math.round(centerY + WAIT_LABEL_OFFSET_Y),
            waitSize.width,
            waitSize.height
        );

        // Nickname, top left
        Dimension nicknameSize = nicknameLabel.getPreferredSize();
        nicknameLabel.setBounds(BUTTON_MARGIN, BUTTON_MARGIN, nicknameSize.width, nicknameSize.height);

        Dimension roomInfoSize = roomInfoLabel.getPreferredSize();
        roomInfoLabel.setBounds(
            BUTTON_MARGIN,
            BUTTON_MARGIN + nicknameSize.height + 4,
            Math.max(300, roomInfoSize.width),
            roomInfoSize.height
        );

        // Winner and end of the turn (never visible together), top center
        winnerLabel.setBounds(0, BUTTON_MARGIN, width, 40);
        endTurnLabel.setBounds(0, BUTTON_MARGIN, width, 40);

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
        if (players.isEmpty()) {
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
        nicknameLabel.setText(LocalPlayerInfo.nickname == null ? "" : "IL TUO NOME: " + LocalPlayerInfo.nickname);

        RoomData roomInfo = LocalPlayerInfo.roomInfo;
        if (roomInfo == null) {
            roomInfoLabel.setText("");
        } else {
            roomInfoLabel.setText(
                "<html>"
                + "Admin: " + roomInfo.getFirstAdminNickname() + "<br>"
                + "Stanza: " + roomInfo.getRoomName() + "<br>"
                + "PIN: " + roomInfo.getPin() + "<br>"
                + "Vite: " + roomInfo.getnLives() + "<br>"
                + "Giocatori: " + roomInfo.getMinPlayers() + "-" + roomInfo.getMaxPlayers() + "<br>"
                + "Timer azione: " + roomInfo.getActionTimer() + " s<br>"
                + "Turni prima del kick: " + roomInfo.getTimeoutKick()
                + "</html>"
            );
        }

        updateVisibility();

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        // Hints for better drawing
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
}