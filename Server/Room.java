package Server;

import Model.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

public class Room extends Thread {
    // Clients
    private PlayersHandler pool;
    private PlayersHandler turn;
    private ServerThread admin;
    
    // Game variables
    private volatile boolean gameStarted = false;
    private RoomData roomData;
    private Object clientData = null;
    private GameData gameData; 
    private HashSet<String> uncoveredCards; 

    // Deck
    private final Deque<String> deck = new ArrayDeque<>();
    private final String COVERED_CODE = "000";
    private final String SPECIAL_LOSE_CODE = "PRE";
    private final String SPECIAL_SAVE_CODE = "SCA";
    private final int BLOCK_VALUE = 10;
    private final int JUMP_VALUE = 9;

    public Room(RoomData data) {
        this.pool = new PlayersHandler();
        this.turn = new PlayersHandler();
        this.admin = null;
        
        this.roomData = data;
        this.gameData = new GameData();
        this.uncoveredCards = new HashSet<>();
    }

    public synchronized void closeRoom() {
        for (Player p : pool) {
            try {
                p.getClient().notifyClose();
                p.getClient().close();
            } catch (Exception e) {
                System.err.println("Error in closing a room: " + e.getMessage());
            }
        }
    }

    public synchronized void joinRoom(ServerThread client, String pin, String nickname) throws Exception {
        if (this.roomData.getPin().equals(pin) && 
            this.roomData.getMaxPlayers() > this.pool.size()
        ) {
            // Unique nickname 
            if (this.pool.containsByNickname(nickname)) {
                int i = 1;
                while (this.pool.containsByNickname(nickname+String.valueOf(i))) {
                    i++;
                }
                nickname += String.valueOf(i);
            }
            this.pool.add(new Player(nickname, client)); 

            System.out.println("N client: " + this.pool.size());

            // Set admin 
            if (this.pool.size() == 1) admin = client;
        }
        else {
            throw new Exception("Client refused");
        } 
    }

    public synchronized void removeClient(ServerThread client) throws Exception {
        if (this.pool.containsByClient(client)) {
            // Remove from pool
            this.pool.removeByClient(client);

            // Remove from turn
            if (this.turn.containsByClient(client)) {
                String nick = this.turn.getByClient(client).getNickname();

                if (this.gameData.getPlayerByName(nick).isDealer()) {
                    int d = this.turn.indexOfNickname(nick) - 1;
                    String ds;
                    if (d == -1) {
                        ds = this.turn.getLast().getNickname();
                    }
                    else {
                        ds = this.turn.get(d).getNickname();
                    }

                    this.gameData.getPlayerByName(ds).setDealer(true);
                }

                //remove
                this.gameData.removePlayerByName(nick);
                this.turn.removeByClient(client);
            }

            // Find new admin (take the first)
            if (client == this.admin) {
                this.admin = this.pool.get(0).getClient();
            }
        }
        else {
            throw new Exception("Thread not found");
        }
    }

    public synchronized void playerToSpectator(ServerThread client) {
        if (this.turn.containsByClient(client)) {
            String nick = this.turn.getByClient(client).getNickname();

            // Put dealer the previous player
            if (this.gameData.getPlayerByName(nick).isDealer()) {
                int d = this.turn.indexOfNickname(nick) - 1;
                String ds;
                if (d == -1) {
                    ds = this.turn.getLast().getNickname();
                }
                else {
                    ds = this.turn.get(d).getNickname();
                }

                this.gameData.getPlayerByName(ds).setDealer(true);
            }

            //remove
            this.gameData.removePlayerByName(nick);
            this.turn.removeByClient(client);
        }
    }

    public synchronized boolean startGame(ServerThread askedBy) {
        if (!this.gameStarted && 
            askedBy == this.admin &&
            this.pool.size() >= this.roomData.getMinPlayers()
        ) {
            // Notify all the other clients
            for (Player p : this.pool) {
                if (p.getClient() != this.admin)
                    p.getClient().notifyGameStart();
            }

            System.out.println("GAME STARTING");
            this.gameStarted = true;   
        }

        return this.gameStarted;
    }

    public synchronized String getRoomName() {
        return roomData.getRoomName();
    }

    public synchronized void setClientData(Object data) {
        this.clientData = data;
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
        for (Player p : this.pool) {
            p.getClient().sendGameData(gameData);
        }
    }

    private synchronized void broadcastGameData() {
        GameData base = new GameData(this.gameData);
        for (int i = 0; i < base.size(); i++) {
            PlayerData p = base.getPlayer(i);
            if (uncoveredCards.contains(p.getCard())) continue;
            p.setCard(COVERED_CODE);
        }

        for (Player p : this.pool) {
            if (this.turn.containsByClient(p.getClient())) {
                //get info
                String name = p.getNickname();
                GameData temp = new GameData(base);
                String card = gameData.getPlayerByName(name).getCard();

                //set the card
                temp.getPlayerByName(name).setCard(card);

                //send
                p.getClient().sendGameData(temp);
            }
            else {
                p.getClient().sendGameData(base);
            }
        }
    }

    @Override 
    public void run() {
        while (pool.size() > 0) {
            // Wait
            while (!gameStarted) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    System.err.println("Error sleeping: " + e.getMessage());
                }
            }

            // Init gameData
            gameData = new GameData();
            synchronized (this) {
                for (Player p : pool) {
                    PlayerData temp = new PlayerData(p.getNickname(), roomData.getnLives());
                    gameData.addPlayer(temp);
                }
            }

            // Game loop
            while (gameStarted) {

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

                    // Build the turn
                    turn.clear();
                    int dealerIndex = turn.indexOfNickname(dealerNick);

                    // Make the turn based on dealer
                    int j = dealerIndex + 1;
                    for (int i = 0; i < gameData.size(); i++) {
                        if (j >= gameData.size()) j = 0;

                        String nickname = gameData.getPlayer(j).getNick();

                        turn.add(new Player(nickname, pool.getByNickname(nickname).getClient()));

                        j++;
                    }
                }

                // Deal cards
                for (int i = 0; i < turn.size(); i++) {
                    gameData.getPlayerByName(turn.get(i).getNickname()).setCard(deck.peekFirst());
                    deck.removeFirst();
                }

                // Turn
                for (int i = 0; i < turn.size(); i++) {
                    String nick = turn.get(i).getNickname();
                    ServerThread client = turn.get(i).getClient();
                    PlayerData p = gameData.getPlayerByName(nick);
                    p.setMyTurn(true);

                    // Update clients
                    broadcastGameData();

                    // Wait the choice
                    client.askPlay();
                    boolean choice;
                    synchronized (client) {
                        long deadline = System.currentTimeMillis() + (roomData.getActionTimer()*1000);

                        while (clientData == null && client.isConnected()) {
                            long remaining = deadline - System.currentTimeMillis();

                            if (remaining <= 0) {
                                turn.get(i).incrementTurnSkipped();

                                if (turn.get(i).getTurnSkipped() >= roomData.getTimeoutKick()) {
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
                            turn.get(i).resetTurnSkipped();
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

                            // Find the next player (up to the dealer, last in turn) without a jump card
                            while (nextIndex < turn.size()) {
                                PlayerData candidate = gameData.getPlayerByName(turn.get(nextIndex).getNickname());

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
                    // Only the dealer (which is always the last in turn)
                    PlayerData p = gameData.getPlayerByName(turn.getLast().getNickname());
                    // Special immunity
                    if (! (p.getCard().equals(SPECIAL_LOSE_CODE) || p.getCard().equals(SPECIAL_SAVE_CODE) )) {
                        p.setLives(p.getLives()-1);
                    }
                }
                else if (leasts.size() == 4 && min != max) {
                    // Everybody but players with the worst card
                    for (Player p : turn) {
                        String nick = p.getNickname();
                        if (leasts.contains(nick)) continue;

                        PlayerData pd = gameData.getPlayerByName(nick);
                        // Special immunity
                        if (! (pd.getCard().equals(SPECIAL_LOSE_CODE) || pd.getCard().equals(SPECIAL_SAVE_CODE) )) {
                            pd.setLives(pd.getLives()-1);
                        }
                    }
                }

                // Update clients
                broadcastPublicGameData();

                // Find dead players
                for (int i = 0; i < gameData.size(); i++) {
                    PlayerData p = gameData.getPlayer(i);
                    if (p.getLives() <= 0) {
                        playerToSpectator(turn.getByNickname(p.getNick()).getClient());
                    }
                }

                // Check if there is only one player playing
                if (turn.size() <= 1) {
                    String winner = turn.get(0).getNickname();
                    for (Player p : pool) {
                        p.getClient().sendWinner(winner);
                    }

                    gameStarted = false;
                }

                // Wait for new round
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    System.err.println("Error sleeping: " + e.getMessage());
                }
            }
        }
    }
}