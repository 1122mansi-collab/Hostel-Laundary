package app;
 
import exception.DataAccessException;
import exception.InvalidOrderException;
import exception.InvalidStatusTransitionException;
import exception.ResidentNotFoundException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import model.LaundryOrder;
import model.Resident;
import model.ResidentCategory;
import model.ServiceType;
import model.TimeSlot;
import service.LaundryService;
import util.Validator;
 
/** Console menu: reads input, calls LaundryService and prints results. */
public class MenuHandler {
    private final LaundryService service;
    private final Scanner in;
    private boolean echoInput;          // true when input comes from a script, so it shows in the log
 
    public MenuHandler(LaundryService service, Scanner in) {
        this.service = service;
        this.in = in;
    }
 
    public void setEchoInput(boolean echoInput) {
        this.echoInput = echoInput;
    }
 
    private String readLine() {
        String line = in.nextLine();
        if (echoInput) {
            System.out.println(line);
        }
        return line;
    }
 
    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = readLine().trim();
            try {
                switch (choice) {
                    case "1": registerResident(); break;
                    case "2": createOrder(); break;
                    case "3": cancelOrder(); break;
                    case "4": updateStatus(); break;
                    case "5": residentHistory(); break;
                    case "6": pendingOrders(); break;
                    case "7": dailyWorkload(); break;
                    case "8": running = false; break;
                    default: System.out.println("Invalid choice, please enter 1-8.");
                }
            } catch (InvalidOrderException | InvalidStatusTransitionException
                     | ResidentNotFoundException | IllegalArgumentException e) {
                System.out.println("ERROR: " + e.getMessage());
            } catch (DataAccessException e) {
                System.out.println("DATABASE ERROR: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }
 
    private void printMenu() {
        System.out.println();
        System.out.println("===== HOSTEL LAUNDRY PICKUP SCHEDULER =====");
        System.out.println("1. Register resident");
        System.out.println("2. Create pickup request");
        System.out.println("3. Cancel request");
        System.out.println("4. Update order status");
        System.out.println("5. Resident laundry history");
        System.out.println("6. Pending orders");
        System.out.println("7. Daily workload report");
        System.out.println("8. Exit");
        System.out.print("Enter choice: ");
    }
 
    private String ask(String label) {
        System.out.print(label + ": ");
        return readLine();
    }
 
    private <E extends Enum<E>> E askEnum(String label, Class<E> type) {
        StringBuilder options = new StringBuilder();
        for (E e : type.getEnumConstants()) {
            options.append(e.name()).append(' ');
        }
        String text = ask(label + " (" + options.toString().trim() + ")").trim().toUpperCase();
        try {
            return Enum.valueOf(type, text);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid " + label + ": " + text);
        }
    }
 
    private void registerResident() {
        String name = ask("Name");
        String room = ask("Room number (e.g. B-214)");
        if (!Validator.isValidRoom(room)) {
            throw new IllegalArgumentException("Room number must look like B-214");
        }
        ResidentCategory cat = askEnum("Category", ResidentCategory.class);
        TimeSlot slot = askEnum("Preferred slot", TimeSlot.class);
        Resident r = service.registerResident(name, room, cat, slot);
        System.out.println("Resident registered: " + r);
    }
 
    private void createOrder() {
        int id = Validator.parsePositiveInt(ask("Resident ID"), "Resident ID");
        ServiceType type = askEnum("Service", ServiceType.class);
        int qty = Validator.parsePositiveInt(ask("Number of garments"), "Garments");
        LocalDate date = Validator.parseDate(ask("Pickup date (yyyy-MM-dd)"));
        TimeSlot slot = askEnum("Slot", TimeSlot.class);
        LaundryOrder o = service.createOrder(id, type, qty, date, slot);
        String slotInfo = o.isSlotConfirmed()
                ? "CONFIRMED"
                : "WAITLISTED (position " + service.queuePosition(o) + ")";
        System.out.printf("Order #%d created | Slot: %s | Charge: Rs. %.2f%n",
                o.getOrderId(), slotInfo, o.getCharge());
    }
 
    private void cancelOrder() {
        int id = Validator.parsePositiveInt(ask("Order ID"), "Order ID");
        Optional<LaundryOrder> promoted = service.cancelOrder(id);
        System.out.println("Order #" + id + " cancelled.");
        promoted.ifPresent(p -> System.out.println(
                "Waiting order #" + p.getOrderId() + " promoted to CONFIRMED."));
    }
 
    private void updateStatus() {
        int id = Validator.parsePositiveInt(ask("Order ID"), "Order ID");
        LaundryOrder before = service.findOrder(id);
        var old = before.getStatus();
        LaundryOrder o = service.updateStatus(id);
        System.out.println("Order #" + id + ": " + old + " -> " + o.getStatus());
    }
 
    private void residentHistory() {
        int id = Validator.parsePositiveInt(ask("Resident ID"), "Resident ID");
        Resident r = service.findResident(id);
        List<LaundryOrder> list = service.residentHistory(id);
        System.out.println("--- Laundry history: " + r + " ---");
        if (list.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }
        list.forEach(System.out::println);
        System.out.printf("Total charges: Rs. %.2f%n", service.totalCharges(id));
    }
 
    private void pendingOrders() {
        List<LaundryOrder> list = service.pendingOrders();
        System.out.println("--- Pending orders (" + list.size() + ") ---");
        list.forEach(System.out::println);
    }
 
    private void dailyWorkload() {
        Map<LocalDate, Long> orders = service.dailyWorkload();
        Map<LocalDate, Integer> garments = service.dailyGarments();
        System.out.println("--- Daily workload ---");
        System.out.printf("%-12s %8s %10s%n", "Date", "Orders", "Garments");
        orders.forEach((d, n) -> System.out.printf("%-12s %8d %10d%n", d, n, garments.get(d)));
        System.out.println("Waiting queue size: " + service.waitingCount());
    }
}
