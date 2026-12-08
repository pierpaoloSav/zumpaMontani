package Shared;

import java.io.Serializable;

public class RoomData implements Serializable {
    private static final int MIN_LIVES = 1;
    private static final int MAX_LIVES = 5;
    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 30;
    private static final int MIN_ACTION_TIMER = 10;
    private static final int MAX_ACTION_TIMER = 30;
    private static final int MIN_TIMEOUT_KICK = 1;
    private static final int MAX_TIMEOUT_KICK = 5;
    private static final int PIN_LENGTH = 5;
    private static final int MAX_NAME_LENGTH = 20;

    private final String firstAdminNickname;
    private final String roomName;
    private final String pin;
    private final int nLives;
    private final int maxPlayers;
    private final int minPlayers;
    private final int actionTimer; //time in seconds for each player's turn
    private final int timeoutKick; //number of turns a player can be inactive before being kicked

    public RoomData(String firstAdminNickname, String roomName, String pin, int nLives, int maxPlayers,
                    int minPlayers, int actionTimer, int timeoutKick) {
        if (firstAdminNickname == null || firstAdminNickname.isBlank()) {
            throw new IllegalArgumentException("Il nickname non può essere vuoto");
        }
        if (roomName == null || roomName.isBlank()) {
            throw new IllegalArgumentException("Nome della stanza mancante");
        }
        if (roomName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Nome della stanza non valido (massimo " + MAX_NAME_LENGTH + " caratteri)");
        }
        if (pin == null || pin.isBlank()) {
            throw new IllegalArgumentException("PIN mancante");
        }
        if (pin.length() != PIN_LENGTH) {
            throw new IllegalArgumentException("PIN non valido (deve contenere esattamente " + PIN_LENGTH + " caratteri)");
        }
        if (nLives < MIN_LIVES || nLives > MAX_LIVES) {
            throw new IllegalArgumentException("Numero di vite non valido (minimo " + MIN_LIVES + " e massimo " + MAX_LIVES + ")");
        }
        if (maxPlayers < MIN_PLAYERS || maxPlayers > MAX_PLAYERS) {
            throw new IllegalArgumentException("Numero massimo di giocatori non valido (minimo " + MIN_PLAYERS + " e massimo " + MAX_PLAYERS + ")");
        }
        if (minPlayers < MIN_PLAYERS || minPlayers > maxPlayers) {
            throw new IllegalArgumentException("Numero minimo di giocatori non valido (minimo " + MIN_PLAYERS + " e massimo " + MAX_PLAYERS + ")");
        }
        if (actionTimer < MIN_ACTION_TIMER || actionTimer > MAX_ACTION_TIMER) {
            throw new IllegalArgumentException("Timer azione non valido (minimo " + MIN_ACTION_TIMER + " e massimo " + MAX_ACTION_TIMER + ")");
        }
        if (timeoutKick < MIN_TIMEOUT_KICK || timeoutKick > MAX_TIMEOUT_KICK) {
            throw new IllegalArgumentException("Numero di turni prima del kick non valido (minimo " + MIN_TIMEOUT_KICK + " e massimo " + MAX_TIMEOUT_KICK + ")");
        }

        this.firstAdminNickname = firstAdminNickname;
        this.roomName = roomName;
        this.pin = pin;
        this.nLives = nLives;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.actionTimer = actionTimer;
        this.timeoutKick = timeoutKick;
    }

    public RoomData(RoomData copy) {
        if (copy == null) {
            throw new IllegalArgumentException("RoomData da copiare non può essere null");
        }

        this.firstAdminNickname = copy.getFirstAdminNickname();
        this.roomName = copy.getRoomName();
        this.pin = copy.getPin();
        this.nLives = copy.getnLives();
        this.maxPlayers = copy.getMaxPlayers();
        this.minPlayers = copy.getMinPlayers();
        this.actionTimer = copy.getActionTimer();
        this.timeoutKick = copy.getTimeoutKick();
    }
 
    public String getFirstAdminNickname() {
        return firstAdminNickname;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getPin() {
        return pin;
    }

    public int getnLives() {
        return nLives;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    public int getMinPlayers() {
        return minPlayers;
    }

    public int getActionTimer() {
        return actionTimer;
    }

    public int getTimeoutKick() {
        return timeoutKick;
    }
}