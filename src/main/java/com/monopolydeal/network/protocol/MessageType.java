package com.monopolydeal.network.protocol;

/**
 * Every kind of message that can travel between client and server over the WebSocket. The type
 * tells the receiver how to interpret the message's JSON payload (see {@link Message}). Roughly:
 * client→server requests (JOIN_GAME, ACTION_REQUEST, *_RESPONSE) and server→client updates
 * (LOBBY_UPDATE, GAME_STATE_UPDATE, GAME_EVENT, *_REQUEST, GAME_OVER, ERROR).
 */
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