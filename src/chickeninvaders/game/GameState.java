package chickeninvaders.game;

public enum GameState {
    LEVEL_INTRO,
    LEVEL_ENTERING,
    RUNNING,

    BOSS_TRANSITION,
    LEVEL_COMPLETE,

    PAUSED,
    RESUME_COUNTDOWN,
    GAME_OVER,
    WIN
}