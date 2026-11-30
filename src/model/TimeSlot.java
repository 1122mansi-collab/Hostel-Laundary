package model;
 
/** Daily collection slots. */
public enum TimeSlot {
    MORNING("07:00-09:00"),
    AFTERNOON("13:00-15:00"),
    EVENING("18:00-20:00");
 
    private final String window;
 
    TimeSlot(String window) {
        this.window = window;
    }
 
    public String getWindow() {
        return window;
    }
}