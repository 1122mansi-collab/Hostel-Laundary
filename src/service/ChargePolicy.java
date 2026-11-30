package service;
 
import model.LaundryOrder;
import model.Resident;
 
/** Strategy interface: different pricing rules can be plugged in without touching LaundryService. */
public interface ChargePolicy {
    double calculate(LaundryOrder order, Resident resident);
}
