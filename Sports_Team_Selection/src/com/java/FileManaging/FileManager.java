package com.java.FileManaging;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

import com.java.ChldClasses.Attacker;
import com.java.ChldClasses.Defender;
import com.java.Player.Player;

public class FileManager {
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path PLAYERS_FILE = DATA_DIR.resolve("players.txt");
    private static final Path TEAM_FILE = DATA_DIR.resolve("team.txt");
    private static final Path REPORT_FILE = DATA_DIR.resolve("report.txt");

    public void ensureDataDir() throws IOException {
        if (!Files.exists(DATA_DIR)) {
            Files.createDirectories(DATA_DIR);
        }
    }

    public List<Player> loadPlayers() throws IOException {
        ensureDataDir();
        List<Player> loadedPlayers = new ArrayList<>();
        Set<Integer> seenIds = new HashSet<>();
        Set<Integer> seenJerseys = new HashSet<>();

        if (!Files.exists(PLAYERS_FILE)) {
            return loadedPlayers; // Missing file means empty list on first run
        }

        try (BufferedReader reader = Files.newBufferedReader(PLAYERS_FILE, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    throw new IOException("Invalid blank line in players.txt at line " + lineNumber);
                }
                String[] fields = line.split("\\|", -1);
                if (fields.length != 5) {
                    throw new IOException("Invalid field count in players.txt at line " + lineNumber);
                }

                try {
                    int id = Integer.parseInt(fields[0].trim());
                    String type = fields[1].trim();
                    String name = fields[2].trim();
                    int jersey = Integer.parseInt(fields[3].trim());
                    String[] ratingParts = fields[4].split(",", -1);

                    if (id <= 0 || seenIds.contains(id)) {
                        throw new IllegalArgumentException("Invalid or duplicate ID.");
                    }
                    if (seenJerseys.contains(jersey)) {
                        throw new IllegalArgumentException("Duplicate jersey number.");
                    }
                    if (ratingParts.length != 3) {
                        throw new IllegalArgumentException("Must have 3 ratings.");
                    }

                    int[] ratings = new int[3];
                    for (int i = 0; i < 3; i++) {
                        ratings[i] = Integer.parseInt(ratingParts[i].trim());
                    }

                    Player p;
                    if ("ATTACKER".equals(type)) {
                        p = new Attacker(id, name, jersey, ratings);
                    } else if ("DEFENDER".equals(type)) {
                        p = new Defender(id, name, jersey, ratings);
                    } else {
                        throw new IllegalArgumentException("Invalid player type: " + type);
                    }

                    seenIds.add(id);
                    seenJerseys.add(jersey);
                    loadedPlayers.add(p);
                } catch (Exception e) {
                    throw new IOException("Corrupt record in players.txt at line " + lineNumber + ": " + e.getMessage(), e);
                }
            }
        }
        return loadedPlayers;
    }

    public int[] loadTeam(Set<Integer> validPlayerIds) throws IOException {
        ensureDataDir();
        if (!Files.exists(TEAM_FILE)) {
            return new int[5]; // Missing team.txt defaults to five zeros
        }

        try (BufferedReader reader = Files.newBufferedReader(TEAM_FILE, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            if (line == null || line.isBlank()) {
                throw new IOException("team.txt is empty at line 1.");
            }
            if (reader.readLine() != null) {
                throw new IOException("team.txt must contain exactly one line (extra content at line 2).");
            }

            String[] parts = line.split(",", -1);
            if (parts.length != 5) {
                throw new IOException("team.txt at line 1 must contain exactly 5 comma-separated IDs.");
            }

            int[] slots = new int[5];
            Set<Integer> seenInTeam = new HashSet<>();
            for (int i = 0; i < 5; i++) {
                int id;
                try {
                    id = Integer.parseInt(parts[i].trim());
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid number in team.txt at line 1.");
                }

                if (id < 0) {
                    throw new IOException("Negative player ID in team.txt at line 1.");
                }
                if (id != 0) {
                    if (!validPlayerIds.contains(id)) {
                        throw new IOException("Referenced player ID " + id + " does not exist (team.txt line 1).");
                    }
                    if (!seenInTeam.add(id)) {
                        throw new IOException("Duplicate player ID " + id + " in team.txt at line 1.");
                    }
                }
                slots[i] = id;
            }
            return slots;
        }
    }

    public void savePlayers(List<Player> players) throws IOException {
        ensureDataDir();
        Path tempFile = DATA_DIR.resolve("players.tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
            for (Player p : players) {
                int[] r = p.getRatings();
                String line = String.format("%d|%s|%s|%d|%d,%d,%d",
                        p.getId(),
                        p.getRoleLabel(),
                        p.getName(),
                        p.getJerseyNumber(),
                        r[0], r[1], r[2]);
                writer.write(line);
                writer.newLine();
            }
        }
        Files.move(tempFile, PLAYERS_FILE, StandardCopyOption.REPLACE_EXISTING);
    }

    public void saveTeam(int[] slots) throws IOException {
        ensureDataDir();
        Path tempFile = DATA_DIR.resolve("team.tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
            writer.write(String.format("%d,%d,%d,%d,%d",
                    slots[0], slots[1], slots[2], slots[3], slots[4]));
            writer.newLine();
        }
        Files.move(tempFile, TEAM_FILE, StandardCopyOption.REPLACE_EXISTING);
    }

    public void saveReport(List<String> reportLines) throws IOException {
        ensureDataDir();
        Path tempFile = DATA_DIR.resolve("report.tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
            for (String line : reportLines) {
                writer.write(line);
                writer.newLine();
            }
        }
        Files.move(tempFile, REPORT_FILE, StandardCopyOption.REPLACE_EXISTING);
    }
}
