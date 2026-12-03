package com.java.FivePlayerPractice;

public class PracticeGroup {
    private final int[] playerIds;

    public PracticeGroup() {
        this.playerIds = new int[5]; // Defaults to all 0s (Empty)
    }

    public PracticeGroup(int[] initialIds) {
        if (initialIds == null || initialIds.length != 5) {
            throw new IllegalArgumentException("Practice group must have exactly 5 slots.");
        }
        this.playerIds = initialIds.clone();
    }

    public int[] getPlayerIds() {
        return playerIds.clone();
    }

    public void setPlayerIds(int[] ids) {
        if (ids == null || ids.length != 5) {
            throw new IllegalArgumentException("Practice group must have exactly 5 slots.");
        }
        System.arraycopy(ids, 0, this.playerIds, 0, 5);
    }

    public boolean containsPlayer(int playerId) {
        if (playerId == 0) return false;
        for (int id : playerIds) {
            if (id == playerId) {
                return true;
            }
        }
        return false;
    }

    /**
     * Assigns a playerId to a 1-based slot (1 to 5).
     * Returns true if changed, false if already in that exact slot.
     * Throws IllegalArgumentException if already in another slot.
     */
    public boolean assign(int slot, int playerId) {
        if (slot < 1 || slot > 5) {
            throw new IllegalArgumentException("Slot must be between 1 and 5.");
        }
        int index = slot - 1;

        // Assigning the same player to the same slot leaves it unchanged
        if (playerIds[index] == playerId) {
            return false;
        }

        // Reject a player already in another slot
        if (containsPlayer(playerId)) {
            throw new IllegalArgumentException("Player already selected.");
        }

        playerIds[index] = playerId;
        return true;
    }

    public void clear(int slot) {
        if (slot < 1 || slot > 5) {
            throw new IllegalArgumentException("Slot must be between 1 and 5.");
        }
        playerIds[slot - 1] = 0;
    }
}
