package model;
 
/** Laundry service offered, with its rate per garment in rupees. */
public enum ServiceType {
    WASH_FOLD(10.0),
    WASH_IRON(15.0),
    IRON_ONLY(6.0),
    DRY_CLEAN(60.0);
 
    private final double ratePerGarment;
 
    ServiceType(double ratePerGarment) {
        this.ratePerGarment = ratePerGarment;
    }
 
    public double getRatePerGarment() {
        return ratePerGarment;
    }
}
