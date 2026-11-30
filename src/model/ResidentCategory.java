package model;
 
/** Resident category; the discount is applied on the base charge. */
public enum ResidentCategory {
    STANDARD(0.0),
    PREMIUM(0.10),
    MONTHLY_PLAN(0.20);
 
    private final double discount;
 
    ResidentCategory(double discount) {
        this.discount = discount;
    }
 
    public double getDiscount() {
        return discount;
    }
}

