package com.stitchsync.common.enums;

public enum OrderStatus {
    PLACED,
    CONFIRMED,
    IN_PROGRESS,
    READY,
    DELIVERED,
    CANCELLED;

    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case PLACED      -> next == CONFIRMED   || next == CANCELLED;
            case CONFIRMED   -> next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS -> next == READY;
            case READY       -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }
}