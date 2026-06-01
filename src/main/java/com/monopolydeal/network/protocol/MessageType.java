package com.monopolydeal.network.protocol;

public enum MessageType {
    JOIN_GAME,
    LOBBY_UPDATE,
    GAME_STARTED,
    ACTION_REQUEST,
    ACTION_RESPONSE,
    REACTION_REQUEST,
    REACTION_RESPONSE,
    PAYMENT_REQUEST,
    PAYMENT_RESPONSE,
    GAME_STATE_UPDATE,
    GAME_EVENT,
    GAME_OVER,
    ERROR
}