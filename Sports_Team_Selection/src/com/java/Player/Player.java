package com.java.Player;

public abstract class Player {
    private final int id;
    private final String name;
    private final int jerseyNumber;
    private int[] ratings; // [0] Fitness, [1] Speed, [2] Teamwork

    public Player(int id, String name, int jerseyNumber, int[] ratings) {
        if (id <= 0) {
            throw new IllegalArgumentException("Player ID must be positive.");
        }
        if (name == null || name.isBlank() || name.contains("|") || name.contains("\n") || name.contains("\r")) {
            throw new IllegalArgumentException("Name cannot be blank or contain '|' or line breaks.");
        }
        if (jerseyNumber < 1 || jerseyNumber > 99) {
            throw new IllegalArgumentException("Jersey number must be between 1 and 99.");
        }
        this.id = id;
        this.name = name.trim();
        this.jerseyNumber = jerseyNumber;
        setRatings(ratings);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getJerseyNumber() {
        return jerseyNumber;
    }

    public int[] getRatings() {
        return ratings.clone(); // Defensive copy
    }

    public void setRatings(int[] newRatings) {
        if (newRatings == null || newRatings.length != 3) {
            throw new IllegalArgumentException("Exactly 3 ratings are required.");
        }
        for (int r : newRatings) {
            if (r < 0 || r > 10) {
                throw new IllegalArgumentException("Ratings must be between 0 and 10.");
            }
        }
        this.ratings = newRatings.clone(); // Defensive copy
    }

    public int totalRating() {
        int total = 0;
        for (int rating : ratings) {
            total += rating;
        }
        return total;
    }

    public abstract String getRoleLabel();
}
