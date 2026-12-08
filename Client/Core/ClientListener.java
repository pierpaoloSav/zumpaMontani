package Client.Core;

import Shared.GameData;

/**
 * ClientListener is used to do things in the Ui when something happens in the model 
 * Methods are called in the model (listening) but defined outside
 */
public interface ClientListener {
    void onRoomCreationFailed();
    void onRoomJoined();
    void onFailedJoinName();
    void onFailedJoinPin();
    void onFailedGameStart();
    void onFailedJoinFullRoom();

    void onUpdateUi();
    void onGameData(GameData data);
    void onEndGame(String winner);
}