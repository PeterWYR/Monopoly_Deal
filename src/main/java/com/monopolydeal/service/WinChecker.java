package com.monopolydeal.service;

import com.monopolydeal.domain.player.Player;

public class WinChecker {
    public boolean hasWon(Player player) {
        return player.getBoardState().countCompleteSets() >= 3;
    }
}
