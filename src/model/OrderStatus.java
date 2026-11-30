package model;
 
import exception.InvalidStatusTransitionException;
 
/** Order lifecycle: Requested -> Collected -> Washing -> Ready -> Delivered. */
public enum OrderStatus {
    REQUESTED, COLLECTED, WASHING, READY, DELIVERED;
 
    /** Returns the stage that follows this one. */
    public OrderStatus next() {
        if (this == DELIVERED) {
            throw new InvalidStatusTransitionException("Order is already delivered");
        }
        return values()[ordinal() + 1];
    }
}
