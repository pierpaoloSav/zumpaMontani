package Client.Ui;

import Client.App.LocalPlayerInfo;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;

public class PlayerUi extends JPanel {
    // Player variables
    public String nickname;
    public boolean isDealer;
    public int lives;
    public boolean myTurn;
    public boolean change;

    // Swing
    private CardTexture cardTexture;
    private JComponent changeSymbol;

    private JLabel nicknameLabel;
    private JLabel dealerLabel;
    private JLabel livesLabel;
    private JLabel turnLabel;

    private JPanel tag;

    // Size and position variables
    private static final int CONTENT_WIDTH = 140;
    private static final int CONTENT_HEIGHT = 132;
    private static final int OFFSET_X = 6;
    private static final int OFFSET_Y = 18;
    private double uiScale = 1.0;
    private static final int WIDTH = CONTENT_WIDTH + OFFSET_X * 2;
    private static final int HEIGHT = CONTENT_HEIGHT + OFFSET_Y + OFFSET_X;

    // Outline for personal card
    private static final Color OWN_COLOR = new Color(40, 90, 200);
    private static final String OWN_TEXT = "La tua carta";

    // Change symbol
    private static BufferedImage changeImage;

    // Get the change symbol texture (static)
    static {
        try {
            URL resource =
                PlayerUi.class.getResource("/Client/resources/change_symbol.png");

            if (resource != null) {
                changeImage = ImageIO.read(resource);
            } else {
                changeImage = ImageIO.read(
                    new File("resources/change_symbol.png")
                );
            }

            if (changeImage == null) {
                throw new IOException("Invalid image format");
            }

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to load change_symbol.png", e
            );
        }
    }

    public PlayerUi(
        String nickname,
        boolean isDealer,
        int lives,
        boolean myTurn,
        boolean choice,
        String cardCode
    ) {
        // Player data
        this.nickname = nickname;
        this.isDealer = isDealer;
        this.lives = lives;
        this.myTurn = myTurn;
        this.change = choice;

        // JPanel methods
        setLayout(null);
        setOpaque(false);

        // Define Swing components
        cardTexture = new CardTexture(cardCode);
        cardTexture.setBounds(40 + OFFSET_X, OFFSET_Y, 60, 86);
        add(cardTexture);

        changeSymbol = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                if (!change) return;

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );
                g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
                );

                g2.drawImage(changeImage, 0, 0, getWidth(), getHeight(), null);
                g2.dispose();
            }
        };
        changeSymbol.setBounds(104 + OFFSET_X, 25 + OFFSET_Y, 36, 36);
        add(changeSymbol);

        tag = new JPanel(new BorderLayout(4, 3));

        tag.setBackground(new Color(35, 38, 48));

        tag.setBorder(new CompoundBorder(
            new LineBorder(new Color(75, 80, 95), 2, true),
            new EmptyBorder(4, 7, 4, 7)
        ));

        tag.setBounds(OFFSET_X, 88 + OFFSET_Y, CONTENT_WIDTH, 42);

        nicknameLabel = new JLabel(nickname);
        nicknameLabel.setForeground(Color.WHITE);
        nicknameLabel.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        dealerLabel = new JLabel();
        dealerLabel.setForeground(new Color(255, 200, 70));
        dealerLabel.setFont(
            new Font("Arial", Font.BOLD, 11)
        );

        livesLabel = new JLabel();
        livesLabel.setForeground(new Color(255, 75, 90));
        livesLabel.setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        turnLabel = new JLabel();
        turnLabel.setForeground(new Color(100, 230, 150));
        turnLabel.setFont(
            new Font("Arial", Font.BOLD, 10)
        );

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        header.add(nicknameLabel, BorderLayout.WEST);
        header.add(dealerLabel, BorderLayout.EAST);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        footer.add(livesLabel, BorderLayout.WEST);
        footer.add(turnLabel, BorderLayout.EAST);

        tag.add(header, BorderLayout.NORTH);
        tag.add(footer, BorderLayout.SOUTH);

        add(tag);

        updateDisplay();
    }

    public void updateDisplay() {
        nicknameLabel.setText(nickname);
        dealerLabel.setText(isDealer ? "M" : "");

        String hearts = "";
        for (int i = 0; i < lives; i++) {
            hearts += "♥ ";
        }

        livesLabel.setText(hearts);
        turnLabel.setText(myTurn ? "TURNO" : "");

        tag.setBorder(new CompoundBorder(
            new LineBorder(
                myTurn
                    ? new Color(80, 230, 140)
                    : new Color(75, 80, 95),
                myTurn ? 2 : 1,
                true
            ),
            new EmptyBorder(4, 7, 4, 7)
        ));

        repaint();
    }

    public void setUpScale(double value) {
        if (value <= 0) {
            throw new IllegalArgumentException(
                "La scala deve essere maggiore di 0"
            );
        }

        uiScale = value;
        revalidate();
        repaint();
    }

    public void setCardCode(String code) {
        cardTexture.setCardCode(code);
    }

    public String getCardCode() {
        return cardTexture.getCardCode();
    }

    public void setLives(int lives) {
        this.lives = Math.max(0, lives);
        updateDisplay();
    }

    public void setMyTurn(boolean myTurn) {
        this.myTurn = myTurn;
        updateDisplay();
    }

    public void setDealer(boolean isDealer) {
        this.isDealer = isDealer;
        updateDisplay();
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
        updateDisplay();
    }

    // True if this player is the one using this client
    private boolean isOwn() {
        return LocalPlayerInfo.nickname != null && LocalPlayerInfo.nickname.equals(nickname);
    }

    // Blue outline for personal player
    private void paintOwnFrame(Graphics2D g2) {
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );
        g2.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        // Frame
        g2.setColor(OWN_COLOR);
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(2, 9, WIDTH - 4, HEIGHT - 11, 14, 14);

        // Tab with the text, on the frame line
        Font font = new Font("Arial", Font.BOLD, 10);
        FontMetrics fm = g2.getFontMetrics(font);
        int tabWidth = fm.stringWidth(OWN_TEXT) + 12;
        int tabHeight = 14;

        g2.setColor(OWN_COLOR);
        g2.fillRoundRect(10, 2, tabWidth, tabHeight, 8, 8);

        g2.setColor(Color.WHITE);
        g2.setFont(font);
        g2.drawString(
            OWN_TEXT,
            16,
            2 + fm.getAscent() + (tabHeight - fm.getHeight()) / 2
        );
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(
            (int) Math.ceil(WIDTH * uiScale),
            (int) Math.ceil(HEIGHT * uiScale)
        );
    }

    @Override
    protected void paintChildren(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.scale(uiScale, uiScale);

        // Draw outline if the player is the one using the client
        if (isOwn()) {
            paintOwnFrame(g2);
        }

        super.paintChildren(g2);
        g2.dispose();
    }
}