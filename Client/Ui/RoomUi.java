package Client.Ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class RoomUi extends JPanel {
    private static final Color BACKGROUND = new Color(22, 24, 32);
    private static final Color CARD = new Color(35, 38, 48);
    private static final Color FIELD = new Color(50, 54, 68);
    private static final Color ACCENT = new Color(35, 100, 75);
    private static final Color INACTIVE = new Color(60, 64, 80);

    private static final String CREATE_CARD = "create";
    private static final String JOIN_CARD = "join";

    // Cards
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    private final JButton createTab = new JButton("Crea stanza");
    private final JButton joinTab = new JButton("Entra in una stanza");

    // Create room
    private final JTextField createNickname = new JTextField(18);
    private final JTextField createName = new JTextField(18);
    private final JTextField createPin = new JTextField(18);
    private final JSpinner lives = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
    private final JSpinner maxPlayers = new JSpinner(new SpinnerNumberModel(8, 2, 30, 1));
    private final JSpinner minPlayers = new JSpinner(new SpinnerNumberModel(2, 2, 30, 1));
    private final JSpinner actionTimer = new JSpinner(new SpinnerNumberModel(30, 5, 300, 5));
    private final JSpinner timeoutKick = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
    private final JButton createButton = new JButton("CREA");

    // Join room
    private final JTextField joinNickname = new JTextField(18);
    private final JTextField joinName = new JTextField(18);
    private final JTextField joinPin = new JTextField(18);
    private final JButton joinButton = new JButton("ENTRA");

    public RoomUi() {
        setLayout(new GridBagLayout());
        setBackground(BACKGROUND);

        // Tabs
        JPanel tabs = new JPanel(new GridLayout(1, 2, 8, 0));
        tabs.setOpaque(false);
        styleButton(createTab);
        styleButton(joinTab);
        tabs.add(createTab);
        tabs.add(joinTab);

        // Cards
        content.setOpaque(false);
        content.add(buildCreateForm(), CREATE_CARD);
        content.add(buildJoinForm(), JOIN_CARD);

        // Switch card with the tabs
        createTab.addActionListener(e -> showCard(CREATE_CARD));
        joinTab.addActionListener(e -> showCard(JOIN_CARD));

        JPanel box = new JPanel(new BorderLayout(0, 12));
        box.setOpaque(false);
        box.add(tabs, BorderLayout.NORTH);
        box.add(content, BorderLayout.CENTER);

        add(box);

        showCard(CREATE_CARD);
    }

    // Forms
    private JPanel buildCreateForm() {
        JPanel form = newForm();

        styleField(createNickname);
        styleField(createName);
        styleField(createPin);
        styleSpinner(lives);
        styleSpinner(maxPlayers);
        styleSpinner(minPlayers);
        styleSpinner(actionTimer);
        styleSpinner(timeoutKick);
        styleButton(createButton);
        createButton.setBackground(ACCENT);

        addRow(form, 0, "Il tuo nome", createNickname);
        addRow(form, 1, "Nome stanza", createName);
        addRow(form, 2, "PIN", createPin);
        addRow(form, 3, "Vite", lives);
        addRow(form, 4, "Giocatori massimi", maxPlayers);
        addRow(form, 5, "Giocatori minimi", minPlayers);
        addRow(form, 6, "Timer azione (s)", actionTimer);
        addRow(form, 7, "Turni senza giocare", timeoutKick);
        addButton(form, 8, createButton);

        return form;
    }

    private JPanel buildJoinForm() {
        JPanel form = newForm();

        styleField(joinNickname);
        styleField(joinName);
        styleField(joinPin);
        styleButton(joinButton);
        joinButton.setBackground(ACCENT);

        addRow(form, 0, "Nickname", joinNickname);
        addRow(form, 1, "Nome stanza", joinName);
        addRow(form, 2, "PIN", joinPin);
        addButton(form, 3, joinButton);

        return form;
    }

    private JPanel newForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(24, 28, 24, 28));
        return form;
    }

    private void addRow(JPanel form, int row, String text, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.anchor = GridBagConstraints.WEST;

        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);

        c.gridx = 0;
        c.insets = new Insets(6, 0, 6, 16);
        form.add(label, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        form.add(field, c);
    }

    private void addButton(JPanel form, int row, JButton button) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(20, 0, 0, 0);
        form.add(button, c);
    }

    // Errors
    public void roomCreationError() {
        //the only possible cause is the name already existing
        JOptionPane.showMessageDialog(this, "Esiste già una stanza con questo nome", "Errore", JOptionPane.ERROR_MESSAGE);
    }

    public void nameError() {
        JOptionPane.showMessageDialog(this, "Stanza non trovata, prova un altro nome", "Errore", JOptionPane.ERROR_MESSAGE);
    }

    public void pinError() {
        JOptionPane.showMessageDialog(this, "Pin errato", "Errore", JOptionPane.ERROR_MESSAGE);
    }

    public void tooManyPlayerError() {
        JOptionPane.showMessageDialog(this, "Limite di giocatori in stanza raggiunto", "Errore", JOptionPane.ERROR_MESSAGE);
    }

    public void gameStartError() {
        //the only possible cause is not enough people to start
        JOptionPane.showMessageDialog(this, "Troppi pochi giocatori per iniziare", "Errore", JOptionPane.ERROR_MESSAGE);
    }

    // Style
    private void styleButton(JButton button) {
        button.setBackground(INACTIVE);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 14f));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setBorder(new EmptyBorder(10, 16, 10, 16));
    }

    private void styleField(JTextField field) {
        field.setBackground(FIELD);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(new EmptyBorder(6, 8, 6, 8));
    }

    private void styleSpinner(JSpinner spinner) {
        JTextField field = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        styleField(field);
        spinner.setBorder(null);
    }

    // Cards
    private void showCard(String name) {
        cardLayout.show(content, name);

        createTab.setBackground(name.equals(CREATE_CARD) ? ACCENT : INACTIVE);
        joinTab.setBackground(name.equals(JOIN_CARD) ? ACCENT : INACTIVE);
    }

    // Getters
    public JButton getCreateButton() { return createButton; }
    public JButton getJoinButton() { return joinButton; }

    public String getCreateNickname() { return createNickname.getText(); }
    public String getCreateName() { return createName.getText(); }
    public String getCreatePin() { return createPin.getText(); }
    public int getLives() { return (Integer) lives.getValue(); }
    public int getMaxPlayers() { return (Integer) maxPlayers.getValue(); }
    public int getMinPlayers() { return (Integer) minPlayers.getValue(); }
    public int getActionTimer() { return (Integer) actionTimer.getValue(); }
    public int getTimeoutKick() { return (Integer) timeoutKick.getValue(); }

    public String getJoinNickname() { return joinNickname.getText(); }
    public String getJoinName() { return joinName.getText(); }
    public String getJoinPin() { return joinPin.getText(); }
}