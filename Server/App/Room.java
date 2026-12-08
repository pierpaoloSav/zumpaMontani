package Server.App;

import Server.Core.Player;
import Server.Core.PlayersHandler;
import Shared.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

public class Room extends Thread {
    // Clients
    private final PlayersHandler pool;
    private final PlayersHandler turnPool; 
    private ServerThread admin;
    private boolean closed = false;
    
    // Game variables
    private RoomData roomData;
    private volatile boolean gameStarted = false;
    private GameData gameData; 
    private Object clientData = null;
    private HashSet<String> uncoveredCards; 
    
    // Deck
    private final Deque<String> deck = new ArrayDeque<>();
    private final String COVERED_CODE = "000";
    private final String SPECIAL_LOSE_CODE = "PRE";
    private final String SPECIAL_SAVE_CODE = "SCA";
    private final int BLOCK_VALUE = 10;
    private final int JUMP_VALUE = 9;

    // Getters/Setters
    public synchronized String getRoomName() {
        return roomData.getRoomName();
    }

    public synchronized RoomData getData() {
        return roomData;
    }

    public synchronized void setClientData(Object data) {
        this.clientData = data;
    }

    private synchronized boolean isEmpty() {
        return pool.size() == 0;
    }

    // Room 
    public Room(RoomData data) {
        this.pool = new PlayersHandler();
        this.admin = null;
        this.roomData = data;

        this.turnPool = new PlayersHandler();
        this.gameData = new GameData();
        this.uncoveredCards = new HashSet<>();
    }

    public synchronized void closeRoom() {
        this.closed = true;
        for (Player player : pool) {
            try {
                player.getClient().notifyClose();
                player.getClient().close();
            } catch (Exception e) {
                System.err.println("Error in closing a room: " + e.getMessage());
            }
        }
    }

    public boolean toDelete() {
        return this.closed;
    }

    // Clients
    public synchronized int joinRoom(ServerThread client, String pin, String[] nickname) {
        if (this.roomData.getPin().equals(pin) && 
            this.roomData.getMaxPlayers() > this.pool.size()
        ) {
            // Unique nickname 
            if (this.pool.containsByNickname(nickname[0])) {
                int i = 1;
                while (this.pool.containsByNickname(nickname[0]+String.valueOf(i))) {
                    i++;
                }
                nickname[0] += String.valueOf(i);
            }
            this.pool.add(new Player(nickname[0], client)); 

            // Set admin 
            if (this.pool.size() == 1) {
                admin = client;
                admin.notifyAdmin();
            }

            // Spectate
            if (gameStarted) {
                GameData base = new GameData(this.gameData);
                for (int i = 0; i < base.size(); i++) {
                    PlayerData p = base.getPlayer(i);
                    if (uncoveredCards.contains(p.getCard())) continue;
                    p.setCard(COVERED_CODE);
                }

                client.sendGameData(base);
            }
        }
        else {
            if (!this.roomData.getPin().equals(pin)) return 1;
            if (!(this.roomData.getMaxPlayers() > this.pool.size())) return 2;
        } 

        return 0;
    }

    public synchronized boolean removeClient(ServerThread client) {
        if (this.pool.containsByClient(client)) {
            // Remove from pool
            this.pool.removeByClient(client);

            // Remove from turnPool
            if (turnPool.containsByClient(client)) {
                String nick = turnPool.getByClient(client).getNickname();
                
                if (this.gameData.getPlayerByName(nick).isDealer()) {
                    int d = this.turnPool.indexOfNickname(nick) - 1;
                    String ds;
                    if (d == -1) {
                        ds = this.turnPool.getLast().getNickname();
                    }
                    else {
                        ds = this.turnPool.get(d).getNickname();
                    }

                    this.gameData.getPlayerByName(ds).setDealer(true);
                }

                //remove
                this.gameData.removePlayerByName(nick);
                this.turnPool.removeByClient(client);
            }

            // Find new admin (take the first)
            if (client == this.admin && !this.isEmpty()) {
                this.admin = this.pool.get(0).getClient();
                admin.notifyAdmin();
            }
        }
        else {
            return false;
        }

        return true;
    }

    public synchronized void playerToSpectator(ServerThread client) {
        if (turnPool.containsByClient(client)) {
            String nick = turnPool.getByClient(client).getNickname();
            
            // Put dealer the previous player
            if (this.gameData.getPlayerByName(nick).isDealer()) {
                String prev = this.turnPool.get(this.turnPool.indexOfNickname(nick)-1).getNickname();
                this.gameData.getPlayerByName(prev).setDealer(true);
            }

            //remove
            this.gameData.removePlayerByName(nick);
            this.turnPool.removeByClient(client);
        }
    }

    // Game
    public synchronized boolean startGame(ServerThread askedBy) {
        if (!this.gameStarted && 
            askedBy == this.admin &&
            this.pool.size() >= this.roomData.getMinPlayers()
        ) {
            // Notify all the other clients
            for (Player player : this.pool) {
                if (player.getClient() != this.admin)
                    player.getClient().notifyGameStart();
            }

            this.gameStarted = true;   
        }

        return this.gameStarted;
    }

    // Game
    private void shuffleDeck() {
        // Init
        char[] seeds = {'B', 'C', 'S', 'D'};
        List<String> cards = new ArrayList<>(40);
        for (int i = 0; i < 40; i++) {
            //seed
            int s = i / 10;
            //n
            int n = (i - s*10) + 1;

            cards.add(seeds[s] + String.format("%02d", n));
        }
        // Special cards
        cards.add(SPECIAL_LOSE_CODE);
        cards.add(SPECIAL_SAVE_CODE);
        // Shuffle
        Collections.shuffle(cards);
        // Put in queue
        deck.clear();
        deck.addAll(cards);
    }

    private synchronized void broadcastPublicGameData() { 
        for (Player player : this.pool) {
            player.getClient().sendGameData(gameData);
        }
    }

    private synchronized void broadcastGameData() {
        GameData base = new GameData(this.gameData);
        for (int i = 0; i < base.size(); i++) {
            PlayerData p = base.getPlayer(i);
            if (uncoveredCards.contains(p.getCard())) continue;
            p.setCard(COVERED_CODE);
        }

        for (Player player : this.pool) {
            ServerThread client = player.getClient();
            if (this.turnPool.containsByClient(client)) {
                //get info
                String name = player.getNickname();
                GameData temp = new GameData(base);
                String card = gameData.getPlayerByName(name).getCard();

                //set the card
                temp.getPlayerByName(name).setCard(card);

                //send
                client.sendGameData(temp);
            }
            else {
                client.sendGameData(base);
            }
        }
    }

    public void gameLoop() {
        if (this.isEmpty()) {
            gameStarted = false;
            return;
        }

        // Prepare class variables
        shuffleDeck();
        uncoveredCards.clear();
        for (int i = 0; i < gameData.size(); i++) {
            gameData.getPlayer(i).setChoice(false);
        }

        synchronized (this) {
            String dealerNick = null;

            // Find the previous dealer
            for (int i = 0; i < gameData.size(); i++) {
                if (gameData.getPlayer(i).isDealer()) {
                    //change and get nick
                    gameData.getPlayer(i).setDealer(false);
                    if (i+1 >= gameData.size()) {
                        gameData.getPlayer(0).setDealer(true);
                        dealerNick = gameData.getPlayer(0).getNick();
                    }
                    else {
                        gameData.getPlayer(i+1).setDealer(true);
                        dealerNick = gameData.getPlayer(i+1).getNick();
                    }
                    break;
                }
            }
            // First round: select random
            if (dealerNick == null) {
                Random rnd = new Random();
                int n = rnd.nextInt(gameData.size());
                gameData.getPlayer(n).setDealer(true);
                dealerNick = gameData.getPlayer(n).getNick();
            }

            // Build the turnPool
            turnPool.clear();
            int dealerIndex = pool.indexOfNickname(dealerNick);

            // Make the turnPool based on dealer
            int j = dealerIndex + 1;
            for (int i = 0; i < pool.size(); i++) {
                if (j >= pool.size()) j = 0;

                Player candidate = pool.get(j);

                // Only players still in game
                if (gameData.getPlayerByName(candidate.getNickname()) != null) {
                    turnPool.add(candidate);
                }

                j++;
            }
        }

        // Deal cards
        for (int i = 0; i < turnPool.size(); i++) {
            gameData.getPlayerByName(turnPool.get(i).getNickname()).setCard(deck.peekFirst());
            deck.removeFirst();
        }
        
        // Turn
        for (int i = 0; i < turnPool.size(); i++) {
            String nick = turnPool.get(i).getNickname();
            ServerThread client = turnPool.get(i).getClient();
            PlayerData p = gameData.getPlayerByName(nick);
            p.setMyTurn(true);

            // Update clients
            broadcastGameData();

            // Wait the choice
            boolean choice;
            synchronized (client) {
                long deadline = System.currentTimeMillis() + (roomData.getActionTimer()*1000);

                while (clientData == null && client.isConnected()) {
                    long remaining = deadline - System.currentTimeMillis();

                    if (remaining <= 0) {
                        turnPool.get(i).incrementTurnSkipped();

                        if (turnPool.get(i).getTurnSkipped() >= roomData.getTimeoutKick()) {
                            playerToSpectator(client);
                        }

                        break;
                    }

                    try {
                        client.wait(remaining);
                    } catch (InterruptedException e) {
                        System.err.println("Error reading data: " + e.getMessage());
                        break;
                    }
                }

                if (clientData != null) {
                    choice = (Boolean)clientData;
                    turnPool.get(i).resetTurnSkipped();
                }
                else {
                    choice = false;
                }

                clientData = null;

                p.setChoice(choice);
            }


            // Execute change
            if (choice) {
                if (p.isDealer()) {
                    // Change with the deck
                    p.setCard(deck.removeFirst());
                }
                else {
                    PlayerData next = null;
                    int nextIndex = i + 1;

                    // Find the next player (up to the dealer, last in turnPool) without a jump card
                    while (nextIndex < turnPool.size()) {
                        PlayerData candidate = gameData.getPlayerByName(turnPool.get(nextIndex).getNickname());

                        if (candidate.getCardValue() != JUMP_VALUE) {
                            next = candidate;
                            break;
                        }

                        // Uncover the jump card
                        uncoveredCards.add(candidate.getCard());
                        nextIndex++;
                    }

                    if (next == null) {
                        // Everyone after me (dealer included) has a jump card: change with the deck
                        p.setCard(deck.removeFirst());
                    }
                    else if (next.getCardValue() == BLOCK_VALUE) {
                        // Block card blocks the exchange
                        uncoveredCards.add(next.getCard());
                    }
                    else {
                        // Exchange cards
                        String temp = next.getCard();
                        next.setCard(p.getCard());
                        p.setCard(temp);
                    }
                }
            }

            p.setMyTurn(false);
        }

        // Calculate the leasts card values
        ArrayList<String> leasts = new ArrayList<>();
        ArrayList<String> highests = new ArrayList<>();

        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;

        for (int i = 0; i < gameData.size(); i++) {
            PlayerData p = gameData.getPlayer(i);
            int v = p.getCardValue();

            // skip special
            if (v == -1) continue;

            if (v < min) {
                leasts.clear();
                leasts.add(p.getNick());
                min = v;
            }
            else if (v == min) {
                leasts.add(p.getNick());
            }

            if (v > max) {
                highests.clear();
                highests.add(p.getNick());
                max = v;
            }
            else if (v == max) {
                highests.add(p.getNick());
            }
        }

        // Find SPECIAL_LOSE_CODE
        PlayerData specialLose = null;
        for (int i = 0; i < gameData.size(); i++) {
            PlayerData p = gameData.getPlayer(i);

            if (SPECIAL_LOSE_CODE.equals(p.getCard())) {
                specialLose = p;
                break;
            }
        }

        // Find losers
        //on second and fourth case if all cards are the same (min == max) its a tie 
        if (specialLose != null) {
            specialLose.setLives(specialLose.getLives()-1);
        }
        else if (leasts.size() == 1) {
            // The player with the worst card
            PlayerData p = gameData.getPlayerByName(leasts.getLast());
            
            // Special immunity
            if (! (p.getCard().equals(SPECIAL_LOSE_CODE) || p.getCard().equals(SPECIAL_SAVE_CODE) )) {
                p.setLives(p.getLives()-1);
            }
        }
        else if (leasts.size() == 2 && min != max) {
            // Players with the highest card
            for (String nick : highests) {
                PlayerData p = gameData.getPlayerByName(nick);
                // Special immunity
                if (! (p.getCard().equals(SPECIAL_LOSE_CODE) || p.getCard().equals(SPECIAL_SAVE_CODE) )) {
                    p.setLives(p.getLives()-1);
                }
            }
        }
        else if (leasts.size() == 3) {
            // Only the dealer (which is always the last in turnPool)
            PlayerData p = gameData.getPlayerByName(turnPool.getLast().getNickname());
            // Special immunity
            if (! (p.getCard().equals(SPECIAL_LOSE_CODE) || p.getCard().equals(SPECIAL_SAVE_CODE) )) {
                p.setLives(p.getLives()-1);
            }
        }
        else if (leasts.size() == 4 && min != max) {
            // Everybody but players with the worst card
            for (Player turnPlayer : turnPool) {
                String nick = turnPlayer.getNickname();
                if (leasts.contains(nick)) continue;

                PlayerData p = gameData.getPlayerByName(nick);
                // Special immunity
                if (! (p.getCard().equals(SPECIAL_LOSE_CODE) || p.getCard().equals(SPECIAL_SAVE_CODE) )) {
                    p.setLives(p.getLives()-1);
                }
            }
        }

        // Update clients
        broadcastPublicGameData();

        // Find dead players
        for (int i = 0; i < gameData.size(); i++) {
            PlayerData p = gameData.getPlayer(i);
            int n = turnPool.indexOfNickname(p.getNick());
            if (p.getLives() <= 0) {
                playerToSpectator(turnPool.get(n).getClient());
            }
        }

        // Check if there is only one player playing
        if (turnPool.size() == 0) {
            gameStarted = false;
            return;
        }
        if (turnPool.size() == 1) {
            String winner = turnPool.get(0).getNickname();
            for (Player player : pool) {
                player.getClient().sendWinner(winner);
            }

            gameStarted = false;
        }

        // Wait for new round
        if (gameStarted) {
            try {
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                System.err.println("Error sleeping: " + e.getMessage());
            }
        }
    }

    // Room loop
    @Override 
    public void run() {
        // Wait initial connection
        while (isEmpty()) {
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                System.err.println("Error sleeping: " + e.getMessage());
            }
        }

        // Loop until room is empty
        while (!isEmpty()) {
            // Wait command for new game to start (or for the room to be emptied)
            while (!gameStarted && !isEmpty()) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    System.err.println("Error sleeping: " + e.getMessage());
                }
            }
            if (isEmpty()) break;

            // Init new game
            gameData = new GameData();
            synchronized (this) {
                for (Player player : pool) {
                    PlayerData temp = new PlayerData(player.getNickname(), roomData.getnLives());
                    gameData.addPlayer(temp);
                }
            }

            // Game loop
            while (gameStarted && !isEmpty()) {
                gameLoop();
            }
        }

        this.closeRoom();
    }
}