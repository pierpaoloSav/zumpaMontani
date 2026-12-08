package Server.Core;

import Server.App.ServerThread;

public class Player {
    private ServerThread client;
    private String nickname;
    private int turnSkipped;

    public Player(String nickname, ServerThread client) {
        this.nickname = nickname;
        this.client = client;
        turnSkipped = 0;
    }

    public ServerThread getClient() {
        return client;
    }

    public String getNickname() {
        return nickname;
    }

    public int getTurnSkipped() {
        return turnSkipped;
    }

    public void incrementTurnSkipped() {
        this.turnSkipped++;
    }

    public void resetTurnSkipped() {
        this.turnSkipped = 0;
    }
}
