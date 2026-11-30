package test;
import exception.InvalidOrderException;
import exception.InvalidStatusTransitionException;
import exception.ResidentNotFoundException;
import java.time.LocalDate;
import java.util.Optional;
import model.LaundryOrder;
import model.OrderStatus;
import model.Resident;
import model.ResidentCategory;
import model.ServiceType;
import model.TimeSlot;
import service.LaundryService;
 
/** Plain-Java test runner covering test cases TC1 to TC10 (no framework needed). */
public class LaundryServiceTest {
    private static int passed = 0;
    private static int failed = 0;
 
    private static void check(String id, String description, boolean ok) {
        System.out.printf("%-5s %-55s %s%n", id, description, ok ? "PASS" : "FAIL");
        if (ok) { passed++; } else { failed++; }
    }
 
    private static LaundryService newService() {
        return new LaundryService(new InMemoryResidentDao(), new InMemoryOrderDao());
    }
 
    public static void main(String[] args) {
        LocalDate day = LocalDate.now().plusDays(1);
 
        // TC1 register resident
        LaundryService s = newService();
        Resident anita = s.registerResident("Anita Sharma", "B-214",
                ResidentCategory.PREMIUM, TimeSlot.MORNING);
        check("TC1", "Register resident returns ID 101", anita.getId() == 101);
 
        // TC2 unknown resident
        boolean thrown = false;
        try { s.createOrder(999, ServiceType.WASH_FOLD, 5, day, TimeSlot.MORNING); }
        catch (ResidentNotFoundException e) { thrown = true; }
        check("TC2", "Unknown resident -> ResidentNotFoundException", thrown);
 
        // TC3 / TC4 slot capacity and queue
        boolean allConfirmed = true;
        for (int i = 0; i < 5; i++) {
            LaundryOrder o = s.createOrder(101, ServiceType.WASH_FOLD, 4, day, TimeSlot.MORNING);
            allConfirmed &= o.isSlotConfirmed();
        }
        check("TC3", "First five bookings of a slot are CONFIRMED", allConfirmed);
        LaundryOrder sixth = s.createOrder(101, ServiceType.WASH_FOLD, 4, day, TimeSlot.MORNING);
        check("TC4", "Sixth booking is WAITLISTED, queue size 1",
                !sixth.isSlotConfirmed() && s.waitingCount() == 1 && s.queuePosition(sixth) == 1);
 
        // TC5 charge
        LaundryOrder priced = s.createOrder(101, ServiceType.WASH_IRON, 10, day, TimeSlot.EVENING);
        check("TC5", "10 WASH_IRON for PREMIUM costs Rs. 135.00", priced.getCharge() == 135.00);
 
        // TC6 invalid transition
        LaundryOrder o1 = s.findOrder(1);
        for (int i = 0; i < 4; i++) { s.updateStatus(1); }
        check("TC6a", "Order reaches DELIVERED after four updates",
                o1.getStatus() == OrderStatus.DELIVERED);
        thrown = false;
        try { s.updateStatus(1); } catch (InvalidStatusTransitionException e) { thrown = true; }
        check("TC6b", "Advancing DELIVERED -> InvalidStatusTransitionException", thrown);
 
        // TC7 invalid quantity
        boolean zero = false, sixty = false;
        try { s.createOrder(101, ServiceType.IRON_ONLY, 0, day, TimeSlot.EVENING); }
        catch (InvalidOrderException e) { zero = true; }
        try { s.createOrder(101, ServiceType.IRON_ONLY, 60, day, TimeSlot.EVENING); }
        catch (InvalidOrderException e) { sixty = true; }
        check("TC7", "Quantity 0 and 60 rejected", zero && sixty);
 
        // TC8 cancel promotes waiting order
        LaundryService s2 = newService();
        s2.registerResident("Rahul Verma", "B-118", ResidentCategory.STANDARD, TimeSlot.EVENING);
        for (int i = 0; i < 5; i++) {
            s2.createOrder(101, ServiceType.WASH_FOLD, 2, day, TimeSlot.AFTERNOON);
        }
        LaundryOrder waiting = s2.createOrder(101, ServiceType.WASH_FOLD, 2, day, TimeSlot.AFTERNOON);
        Optional<LaundryOrder> promoted = s2.cancelOrder(2);
        check("TC8", "Cancelling a confirmed order promotes first waiting order",
                promoted.isPresent() && promoted.get() == waiting && waiting.isSlotConfirmed());
 
        // TC9 past date
        thrown = false;
        try { s2.createOrder(101, ServiceType.WASH_FOLD, 2, LocalDate.now().minusDays(1), TimeSlot.MORNING); }
        catch (InvalidOrderException e) { thrown = true; }
        check("TC9", "Past pickup date rejected", thrown);
 
        // TC10 duplicate room, cancel after collection
        thrown = false;
        try { s2.registerResident("Another", "b-118", ResidentCategory.STANDARD, TimeSlot.MORNING); }
        catch (InvalidOrderException e) { thrown = true; }
        check("TC10a", "Duplicate room number rejected", thrown);
        s2.updateStatus(1);
        thrown = false;
        try { s2.cancelOrder(1); } catch (InvalidOrderException e) { thrown = true; }
        check("TC10b", "Collected order cannot be cancelled", thrown);
 
        // Reports
        check("R1", "Pending orders exclude delivered ones",
                s.pendingOrders().stream().noneMatch(o -> o.getStatus() == OrderStatus.DELIVERED));
        check("R2", "Daily workload counts all orders of the day",
                s.dailyWorkload().get(day) == 7L);
        check("R3", "Total charges for resident 101 are correct",
                Math.abs(s.totalCharges(101) - 351.0) < 0.001);   // 6 x 36.00 + 135.00
 
        System.out.println();
        System.out.printf("Result: %d passed, %d failed%n", passed, failed);
        if (failed > 0) { System.exit(1); }
    }
}
