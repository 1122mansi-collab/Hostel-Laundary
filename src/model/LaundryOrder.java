package model;
 
import java.time.LocalDate;
 
/** One laundry pickup request and its progress. */
public class LaundryOrder {
    private int orderId;
    private final int residentId;
    private final ServiceType serviceType;
    private final int garmentQty;
    private final LocalDate pickupDate;
    private final TimeSlot slot;
    private OrderStatus status = OrderStatus.REQUESTED;
    private boolean slotConfirmed;
    private double charge;
 
    public LaundryOrder(int residentId, ServiceType serviceType, int garmentQty,
                        LocalDate pickupDate, TimeSlot slot) {
        this.residentId = residentId;
        this.serviceType = serviceType;
        this.garmentQty = garmentQty;
        this.pickupDate = pickupDate;
        this.slot = slot;
    }
 
    /** Moves the order to its next stage; throws if it is already delivered. */
    public void advanceStatus() {
        this.status = status.next();
    }
 
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public int getResidentId() { return residentId; }
    public ServiceType getServiceType() { return serviceType; }
    public int getGarmentQty() { return garmentQty; }
    public LocalDate getPickupDate() { return pickupDate; }
    public TimeSlot getSlot() { return slot; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public boolean isSlotConfirmed() { return slotConfirmed; }
    public void setSlotConfirmed(boolean slotConfirmed) { this.slotConfirmed = slotConfirmed; }
    public double getCharge() { return charge; }
    public void setCharge(double charge) { this.charge = charge; }
 
    @Override
    public String toString() {
        return String.format("Order #%d | Resident %d | %s x%d | %s %s | %s | %s | Rs. %.2f",
                orderId, residentId, serviceType, garmentQty, pickupDate, slot, status,
                slotConfirmed ? "CONFIRMED" : "WAITLISTED", charge);
    }
}

