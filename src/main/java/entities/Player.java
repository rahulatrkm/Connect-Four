package entities;

public class Player {
    private String playerId;
    private DiscColor color;

    public Player(String playerId, DiscColor color) {
        this.playerId = playerId;
        this.color = color;
    }

    public String getPlayerId() {
        return playerId;
    }

    public DiscColor getColor() {
        return color;
    }
}
