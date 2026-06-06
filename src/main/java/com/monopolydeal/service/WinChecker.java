package com.monopolydeal.service;

import com.monopolydeal.domain.player.Player;

/** Win condition: a player wins as soon as they hold 3 complete property sets of any colours. */
public class WinChecker {
    public boolean hasWon(Player player) {
        return player.getBoardState().countCompleteSets() >= 3;
    }
}
