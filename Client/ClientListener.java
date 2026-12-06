package Client;

import Model.GameData;

/**
 * ClientListener is used to do things in the Ui when something happens in the model 
 * Methods are called in the model (listening) but defined outside
 */
public interface ClientListener {
    void onRoomJoined();
    void onFailedJoinName();
    void onFailedJoinPin();
    void onGameData(GameData data);
}