package com.monopolydeal.domain.value;

/** The distinct effects an action card can have; {@code ActionResolver} switches on this. */
public enum ActionType {
    PASS_GO,
    RENT,
    DOUBLE_RENT,
    BIRTHDAY,
    DEBT_COLLECTOR,
    SLY_DEAL,
    FORCED_DEAL,
    DEAL_BREAKER,
    JUST_SAY_NO,
    HOUSE,
    HOTEL
}
