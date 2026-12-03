package br.com.bkd.apiprinterapp.enums;

public enum OrderStatus {
    PENDING_QUOTE,
    QUOTED,
    APPROVED,
    IN_PRODUCTION,
    FINISHED,
    DELIVERED,
    CANCELED;

    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case PENDING_QUOTE -> next == QUOTED || next == CANCELED;
            case QUOTED -> next == APPROVED || next == PENDING_QUOTE || next == CANCELED;
            case APPROVED -> next == IN_PRODUCTION || next == CANCELED;
            case IN_PRODUCTION -> next == FINISHED || next == CANCELED;
            case FINISHED -> next == DELIVERED;
            case DELIVERED, CANCELED -> false;
        };
    }

    public boolean isClosed() {
        return this == DELIVERED || this == CANCELED;
    }
}
