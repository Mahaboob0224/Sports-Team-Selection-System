package com.java.TService;

import java.io.IOException;
import java.util.*;
import com.java.ChldClasses.*;
import com.java.FileManaging.*;
import com.java.FivePlayerPractice.*;
import com.java.Player.*;

public class TeamService {
    private final List<Player> players;
    private final Set<Integer> jerseys;
    private final PracticeGroup practiceGroup;
    private final FileManager fileManager;
    private int nextId;

    public TeamService(FileManager fileManager) throws IOException {
        this.fileManager = fileManager;
        this.players = new ArrayList<>();
        this.jerseys = new HashSet<>();
        this.practiceGroup = new PracticeGroup();
        loadData();
    }

    private void loadData() throws IOException {
        List<Player> loadedPlayers = fileManager.loadPlayers();
        Set<Integer> validIds = new HashSet<>();
        int maxId = 0;

        for (Player p : loadedPlayers) {
            validIds.add(p.getId());
            if (p.getId() > maxId) {
                maxId = p.getId();
            }
        }

        int[] loadedSlots = fileManager.loadTeam(validIds);

        // Commit to memory only after both files pass validation
        players.clear();
        jerseys.clear();
        for (Player p : loadedPlayers) {
            players.add(p);
            jerseys.add(p.getJerseyNumber());
        }
        practiceGroup.setPlayerIds(loadedSlots);
        nextId = maxId + 1;
    }

    public boolean isJerseyUsed(int jerseyNumber) {
        return jerseys.contains(jerseyNumber);
    }

    public Player findPlayerById(int id) {
        for (Player p : players) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    public List<Player> getAllPlayers() {
        return Collections.unmodifiableList(players);
    }

    public Player registerPlayer(int typeChoice, String name, int jerseyNumber, int[] ratings) throws IOException {
        if (isJerseyUsed(jerseyNumber)) {
            throw new IllegalArgumentException("Jersey number already exists.");
        }

        Player newPlayer;
        if (typeChoice == 1) {
            newPlayer = new Attacker(nextId, name, jerseyNumber, ratings);
        } else if (typeChoice == 2) {
            newPlayer = new Defender(nextId, name, jerseyNumber, ratings);
        } else {
            throw new IllegalArgumentException("Invalid player type.");
        }

        players.add(newPlayer);
        jerseys.add(jerseyNumber);
        try {
            fileManager.savePlayers(players);
            nextId++;
            return newPlayer;
        } catch (IOException e) {
            // Cancel change in memory if saving fails
            players.remove(newPlayer);
            jerseys.remove(jerseyNumber);
            throw e;
        }
    }

    public void updateRatings(int playerId, int[] newRatings) throws IOException {
        Player player = findPlayerById(playerId);
        if (player == null) {
            throw new IllegalArgumentException("Player ID not found.");
        }

        int[] oldRatings = player.getRatings();
        player.setRatings(newRatings);
        try {
            fileManager.savePlayers(players);
        } catch (IOException e) {
            // Rollback in memory if saving fails
            player.setRatings(oldRatings);
            throw e;
        }
    }

    public void assignSlot(int slot, int playerId) throws IOException {
        Player player = findPlayerById(playerId);
        if (player == null) {
            throw new IllegalArgumentException("Player ID not found.");
        }

        int[] previousSlots = practiceGroup.getPlayerIds();
        boolean changed = practiceGroup.assign(slot, playerId);
        if (changed) {
            try {
                fileManager.saveTeam(practiceGroup.getPlayerIds());
            } catch (IOException e) {
                practiceGroup.setPlayerIds(previousSlots);
                throw e;
            }
        }
    }

    public void clearSlot(int slot) throws IOException {
        int[] previousSlots = practiceGroup.getPlayerIds();
        practiceGroup.clear(slot);
        try {
            fileManager.saveTeam(practiceGroup.getPlayerIds());
        } catch (IOException e) {
            practiceGroup.setPlayerIds(previousSlots);
            throw e;
        }
    }

    public List<String> generateReportLines() {
        List<String> lines = new ArrayList<>();
        int[] slots = practiceGroup.getPlayerIds();
        int selectedCount = 0;
        int groupTotal = 0;

        lines.add("=== PRACTICE GROUP REPORT ===");
        for (int i = 0; i < slots.length; i++) {
            int id = slots[i];
            if (id == 0) {
                lines.add("Slot " + (i + 1) + ": Empty");
            } else {
                Player p = findPlayerById(id);
                if (p != null) {
                    int total = p.totalRating();
                    selectedCount++;
                    groupTotal += total;
                    lines.add(String.format("Slot %d: [ID %d] %s (%s) - Total Rating: %d",
                            (i + 1), p.getId(), p.getName(), p.getRoleLabel(), total));
                }
            }
        }

        lines.add("-----------------------------");
        if (selectedCount == 0) {
            lines.add("No players selected");
        } else {
            double average = (double) groupTotal / selectedCount;
            lines.add("Selected: " + selectedCount + " | Group total rating: " + groupTotal);
            lines.add(String.format("Average player total: %.2f", average));
        }
        return lines;
    }

    public void showReport(boolean saveToFile) throws IOException {
        List<String> lines = generateReportLines();
        for (String line : lines) {
            System.out.println(line);
        }
        if (saveToFile) {
            fileManager.saveReport(lines);
            System.out.println("Report saved to data/report.txt.");
        }
    }
}