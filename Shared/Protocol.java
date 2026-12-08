package Shared;

public class Protocol {
    public static final String EXIT = "0";

    // Room partecipation
    public static final String CREATE_ROOM_FLAG = "R01";
    public static final String JOIN_ROOM_FLAG = "R02";
    public static final String JOIN_ROOM_SUCCESS = "R021";
    public static final String JOIN_ROOM_FAILED_NAME = "R0201";
    public static final String JOIN_ROOM_FAILED_PIN = "R0202";
    public static final String JOIN_ROOM_FAILED_FULL = "R0203";
    public static final String CREATE_ROOM_SUCCESS = "R011";
    public static final String CREATE_ROOM_FAILED = "R010";
    public static final String ADMIN = "A";

    // Game Start
    public static final String GAME_START_FLAG = "S";
    public static final String GAME_START_SUCCESS = "S1";
    public static final String GAME_START_FAILED = "S0";

    // Game Data
    public static final String GAME_DATA_FLAG = "PD";
    public static final String CHOICE_STAY = "P0";
    public static final String CHOICE_CHANGE = "P1";
    public static final String WINNER_FLAG = "V";

}
