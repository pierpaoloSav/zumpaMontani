package Model;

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

    private final String roomName;
    private final String pin;
    private final int nLives;
    private final int maxPlayers;
    private final int minPlayers;
    private final int actionTimer; //time in seconds for each player's turn
    private final int timeoutKick; //number of turns a player can be inactive before being kicked

    public RoomData(String roomName, String pin, int nLives, int maxPlayers,
                    int minPlayers, int actionTimer, int timeoutKick) {
        if (roomName == null || roomName.isBlank()) {
            throw new IllegalArgumentException("Room name cannot be empty.");
        }
        if (pin == null || pin.isBlank()) {
            throw new IllegalArgumentException("PIN cannot be empty.");
        }
        if (nLives < MIN_LIVES || nLives > MAX_LIVES) {
            throw new IllegalArgumentException("Number of lives is invalid.");
        }
        if (maxPlayers < MIN_PLAYERS || maxPlayers > MAX_PLAYERS) {
            throw new IllegalArgumentException("Maximum number of players is invalid.");
        }
        if (minPlayers < MIN_PLAYERS || minPlayers > maxPlayers) {
            throw new IllegalArgumentException("Minimum players must be at least 2 and cannot exceed the maximum.");
        }
        if (actionTimer < MIN_ACTION_TIMER || actionTimer > MAX_ACTION_TIMER) {
            throw new IllegalArgumentException("Action timer must be between 5 and 300 seconds.");
        }
        if (timeoutKick < MIN_TIMEOUT_KICK || timeoutKick > MAX_TIMEOUT_KICK) {
            throw new IllegalArgumentException("Kick timeout is invalid.");
        }
        if (roomName.isBlank() || roomName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Room name must contain between 1 and 20 characters.");
        }
        if (pin.length() != PIN_LENGTH) {
            throw new IllegalArgumentException("PIN must contain exactly 5 characters.");
        }

        this.roomName = roomName;
        this.pin = pin;
        this.nLives = nLives;
        this.maxPlayers = maxPlayers;
        this.minPlayers = minPlayers;
        this.actionTimer = actionTimer;
        this.timeoutKick = timeoutKick;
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