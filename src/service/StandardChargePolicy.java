package service;
 
import model.LaundryOrder;
import model.Resident;
 
/** Charge = quantity x rate x (1 - category discount), rounded to paise. */
public class StandardChargePolicy implements ChargePolicy {
    @Override
    public double calculate(LaundryOrder order, Resident resident) {
        double base = order.getGarmentQty() * order.getServiceType().getRatePerGarment();
        double total = base * (1 - resident.getCategory().getDiscount());
        return Math.round(total * 100.0) / 100.0;
    }
}
