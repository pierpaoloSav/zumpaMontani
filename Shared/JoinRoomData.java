package Shared;

import java.io.Serializable;

public class JoinRoomData implements Serializable {
    String roomName;
    String roomPin;
    String playerName;

    public JoinRoomData(String roomName, String roomPin, String playerName) {
        if (playerName == null || playerName.isBlank()) {
            throw new IllegalArgumentException("Il nickname non può essere vuoto");
        }

        this.roomName = roomName;
        this.roomPin = roomPin;
        this.playerName = playerName;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getRoomPin() {
        return roomPin;
    }

    public String getPlayerName() {
        return playerName;
    }
}
