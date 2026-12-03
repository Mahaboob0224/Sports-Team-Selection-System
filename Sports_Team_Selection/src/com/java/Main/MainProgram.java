package com.java.Main;
import com.java.FileManaging.*;
import com.java.Player.*;
import com.java.TService.*;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class MainProgram {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        TeamService service;
        try {
            FileManager fileManager = new FileManager();
            service = new TeamService(fileManager);
        } catch (IOException e) {
            System.out.println("Startup file error: " + e.getMessage());
            System.out.println("Please fix or remove the invalid file in the 'data' folder and restart.");
            return;
        }

        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Choose an option: ", 0, 6);
            switch (choice) {
                case 1 -> handleRegisterPlayer(service);
                case 2 -> handleViewPlayers(service);
                case 3 -> handleUpdateRatings(service);
                case 4 -> handleAssignSlot(service);
                case 5 -> handleClearSlot(service);
                case 6 -> handleViewAndSaveReport(service);
                case 0 -> {
                    running = false;
                    System.out.println("Exiting Sports Team Selection System.");
                }
            }
        }
        scanner.close();
    }

    private static void showMenu() {
        System.out.println("\n=== COACH MENU ===");
        System.out.println("1. Register player");
        System.out.println("2. View players");
        System.out.println("3. Update player ratings");
        System.out.println("4. Assign group slot");
        System.out.println("5. Clear group slot");
        System.out.println("6. View group and report");
        System.out.println("0. Exit");
    }

    private static void handleRegisterPlayer(TeamService service) {
        System.out.println("\n--- Register Player ---");
        System.out.println("PLAYER TYPES: 1. Attacker | 2. Defender");
        int type = readInt("Select player type (1-2): ", 1, 2);

        String name;
        while (true) {
            System.out.print("Enter player name: ");
            name = scanner.nextLine().trim();
            if (name.isEmpty() || name.contains("|")) {
                System.out.println("Invalid name. Cannot be blank or contain '|'.");
            } else {
                break;
            }
        }

        int jersey;
        while (true) {
            jersey = readInt("Enter jersey number (1-99): ", 1, 99);
            if (service.isJerseyUsed(jersey)) {
                System.out.println("Jersey number already exists. Try another.");
            } else {
                break;
            }
        }

        int[] ratings = readThreeRatings();

        try {
            Player saved = service.registerPlayer(type, name, jersey, ratings);
            System.out.println("Player " + saved.getId() + " saved. Total rating: " + saved.totalRating());
        } catch (Exception e) {
            System.out.println("Error saving player: " + e.getMessage());
        }
    }

    private static void handleViewPlayers(TeamService service) {
        System.out.println("\n--- Player Records ---");
        List<Player> players = service.getAllPlayers();
        if (players.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        for (Player p : players) {
            int[] r = p.getRatings();
            System.out.printf("ID: %d | %s | %s | Jersey #%d | Ratings (F/S/T): %d, %d, %d | Total: %d%n",
                    p.getId(), p.getRoleLabel(), p.getName(), p.getJerseyNumber(),
                    r[0], r[1], r[2], p.totalRating());
        }
    }

    private static void handleUpdateRatings(TeamService service) {
        System.out.println("\n--- Update Player Ratings ---");
        if (service.getAllPlayers().isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        handleViewPlayers(service);

        Player player;
        while (true) {
            int id = readPositiveInt("Enter Player ID to update: ");
            player = service.findPlayerById(id);
            if (player == null) {
                System.out.println("Unknown Player ID. Try again.");
            } else {
                break;
            }
        }

        int[] newRatings = readThreeRatings();
        try {
            service.updateRatings(player.getId(), newRatings);
            System.out.println("Ratings updated for Player " + player.getId() + ". New total: " + player.totalRating());
        } catch (Exception e) {
            System.out.println("Error updating ratings: " + e.getMessage());
        }
    }

    private static void handleAssignSlot(TeamService service) {
        System.out.println("\n--- Assign Group Slot ---");
        if (service.getAllPlayers().isEmpty()) {
            System.out.println("No records found. Register players first.");
            return;
        }
        handleViewPlayers(service);

        int slot = readInt("Choose group slot (1-5): ", 1, 5);

        int playerId;
        while (true) {
            playerId = readPositiveInt("Enter Player ID to assign: ");
            if (service.findPlayerById(playerId) == null) {
                System.out.println("Unknown Player ID. Try again.");
            } else {
                break;
            }
        }

        try {
            service.assignSlot(slot, playerId);
            System.out.println("Slot " + slot + " updated.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        } catch (IOException e) {
            System.out.println("File error saving team: " + e.getMessage());
        }
    }

    private static void handleClearSlot(TeamService service) {
        System.out.println("\n--- Clear Group Slot ---");
        int slot = readInt("Choose group slot to clear (1-5): ", 1, 5);
        try {
            service.clearSlot(slot);
            System.out.println("Slot " + slot + " cleared.");
        } catch (IOException e) {
            System.out.println("File error saving team: " + e.getMessage());
        }
    }

    private static void handleViewAndSaveReport(TeamService service) {
        System.out.println();
        try {
            service.showReport(false);
            System.out.print("Save report to file? (Y/N): ");
            String answer = scanner.nextLine().trim();
            if (answer.equalsIgnoreCase("Y") || answer.equalsIgnoreCase("YES")) {
                service.showReport(true);
            }
        } catch (IOException e) {
            System.out.println("Error saving report: " + e.getMessage());
        }
    }

    private static int[] readThreeRatings() {
        int fitness = readInt("Enter Fitness rating (0-10): ", 0, 10);
        int speed = readInt("Enter Speed rating (0-10): ", 0, 10);
        int teamwork = readInt("Enter Teamwork rating (0-10): ", 0, 10);
        return new int[]{fitness, speed, teamwork};
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(input);
                if (val < min || val > max) {
                    System.out.println("Please enter a number between " + min + " and " + max + ".");
                } else {
                    return val;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(input);
                if (val <= 0) {
                    System.out.println("Please enter a positive ID.");
                } else {
                    return val;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }
}
