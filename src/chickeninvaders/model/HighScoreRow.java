package chickeninvaders.model;

public record HighScoreRow(String username, int score, int lastLevel, String playedAt) {
}