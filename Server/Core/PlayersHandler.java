
package Server.Core;

import Server.App.ServerThread;
import java.util.ArrayList;
import java.util.Iterator;

public class PlayersHandler implements Iterable<Player> {
    private final ArrayList<Player> players;

    public PlayersHandler() {
        this.players = new ArrayList<>();
    }

    public void add(Player player) {
        players.add(player);
    }

    public Player get(int index) {
        return players.get(index);
    }

    public Player getLast() {
        return players.getLast();
    }

    public int size() {
        return players.size();
    }

    public void clear() {
        players.clear();
    }

    public boolean containsByClient(ServerThread client) {
        return getByClient(client) != null;
    }

    public Player getByClient(ServerThread client) {
        for (Player player : players) {
            if (player.getClient() == client) {
                return player;
            }
        }
        return null;
    }

    public Player getByNickname(String nickname) {
        for (Player player : players) {
            if (player.getNickname().equals(nickname)) {
                return player;
            }
        }
        return null;
    }

    public boolean containsByNickname(String nickname) {
        return getByNickname(nickname) != null;
    }

    public int indexOfNickname(String nickname) {
        for (int i = 0; i < players.size(); i++) {
            if (players.get(i).getNickname().equals(nickname)) {
                return i;
            }
        }
        return -1;
    }

    public void removeByClient(ServerThread client) {
        Player player = getByClient(client);
        if (player != null) {
            players.remove(player);
        }
    }

    @Override
    public Iterator<Player> iterator() {
        return players.iterator();
    }
}