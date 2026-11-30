package model;
 
/** A hostel resident who uses the laundry service. */
public class Resident extends Person {
    private final String roomNo;
    private final ResidentCategory category;
    private final TimeSlot preferredSlot;
 
    public Resident(int id, String name, String roomNo,
                    ResidentCategory category, TimeSlot preferredSlot) {
        super(id, name);
        this.roomNo = roomNo;
        this.category = category;
        this.preferredSlot = preferredSlot;
    }
 
    public String getRoomNo() {
        return roomNo;
    }
 
    public ResidentCategory getCategory() {
        return category;
    }
 
    public TimeSlot getPreferredSlot() {
        return preferredSlot;
    }
 
    @Override
    public String toString() {
        return String.format("#%d %s | Room %s | %s | Pref: %s",
                getId(), getName(), roomNo, category, preferredSlot);
    }
}
