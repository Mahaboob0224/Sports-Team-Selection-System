package com.java.ChldClasses;

import com.java.Player.Player;

public class Attacker extends Player {
    public Attacker(int id, String name, int jerseyNumber, int[] ratings) {
        super(id, name, jerseyNumber, ratings);
    }

    @Override
    public String getRoleLabel() {
        return "ATTACKER";
    }
}
