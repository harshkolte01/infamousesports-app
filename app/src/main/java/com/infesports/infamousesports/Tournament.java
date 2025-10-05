package com.infesports.infamousesports;

public class Tournament {
    private String name;
    private String prizePool;
    private String game;
    private String type;
    private String entry;
    private int imageResource;

    public Tournament(String name, String prizePool, String game, String type, String entry, int imageResource) {
        this.name = name;
        this.prizePool = prizePool;
        this.game = game;
        this.type = type;
        this.entry = entry;
        this.imageResource = imageResource;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getPrizePool() {
        return prizePool;
    }

    public String getGame() {
        return game;
    }

    public String getType() {
        return type;
    }

    public String getEntry() {
        return entry;
    }

    public int getImageResource() {
        return imageResource;
    }
}
