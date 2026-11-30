package service;
 
import dao.OrderDao;
import dao.ResidentDao;
import exception.DataAccessException;
import exception.InvalidOrderException;
import exception.ResidentNotFoundException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import model.LaundryOrder;
import model.OrderStatus;
import model.Resident;
import model.ResidentCategory;
import model.ServiceType;
import model.TimeSlot;
 
/** Business logic: registration, ordering, slot allocation, tracking and reports. */
public class LaundryService {
    private final Map<Integer, Resident> residents = new HashMap<>();
    private final List<LaundryOrder> orders = new ArrayList<>();
    private final SlotManager slotManager = new SlotManager();
    private final ChargePolicy chargePolicy = new StandardChargePolicy();
    private final ResidentDao residentDao;
    private final OrderDao orderDao;
 
    public LaundryService(ResidentDao residentDao, OrderDao orderDao) {
        this.residentDao = residentDao;
        this.orderDao = orderDao;
    }
 
    /** Loads saved residents and orders from the database and rebuilds slot usage. */
    public void loadFromDatabase() {
        try {
            for (Resident r : residentDao.findAll()) {
                residents.put(r.getId(), r);
            }
            for (LaundryOrder o : orderDao.findAll()) {
                orders.add(o);
                slotManager.restore(o);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load data", e);
        }
    }
 
    // ---------------- residents ----------------
    public Resident registerResident(String name, String roomNo,
                                     ResidentCategory category, TimeSlot preferredSlot) {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidOrderException("Resident name cannot be empty");
        }
        boolean roomTaken = residents.values().stream()
                .anyMatch(r -> r.getRoomNo().equalsIgnoreCase(roomNo));
        if (roomTaken) {
            throw new InvalidOrderException("Room " + roomNo + " is already registered");
        }
        try {
            Resident r = new Resident(residentDao.nextId(), name.trim(), roomNo.toUpperCase(),
                    category, preferredSlot);
            residentDao.save(r);
            residents.put(r.getId(), r);
            return r;
        } catch (SQLException e) {
            throw new DataAccessException("Could not save resident", e);
        }
    }
 
    public Resident findResident(int residentId) {
        Resident r = residents.get(residentId);
        if (r == null) {
            throw new ResidentNotFoundException("No resident with id " + residentId);
        }
        return r;
    }
 
    public List<Resident> allResidents() {
        return residents.values().stream()
                .sorted(Comparator.comparingInt(Resident::getId))
                .collect(Collectors.toList());
    }
 
    // ---------------- orders ----------------
    public LaundryOrder createOrder(int residentId, ServiceType type, int qty,
                                    LocalDate date, TimeSlot slot) {
        Resident r = findResident(residentId);
        if (qty <= 0 || qty > 50) {
            throw new InvalidOrderException("Garment quantity must be between 1 and 50");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new InvalidOrderException("Pickup date cannot be in the past");
        }
        LaundryOrder order = new LaundryOrder(residentId, type, qty, date, slot);
        order.setCharge(chargePolicy.calculate(order, r));
        slotManager.allocate(order);
        try {
            orderDao.save(order);
        } catch (SQLException e) {
            throw new DataAccessException("Could not save order", e);
        }
        orders.add(order);
        return order;
    }
 
    public LaundryOrder findOrder(int orderId) {
        return orders.stream()
                .filter(o -> o.getOrderId() == orderId)
                .findFirst()
                .orElseThrow(() -> new InvalidOrderException("Order not found: " + orderId));
    }
 
    public LaundryOrder updateStatus(int orderId) {
        LaundryOrder o = findOrder(orderId);
        o.advanceStatus();
        try {
            orderDao.updateStatus(o.getOrderId(), o.getStatus());
        } catch (SQLException e) {
            throw new DataAccessException("Could not update status", e);
        }
        return o;
    }
 
    /** Cancels a REQUESTED order and promotes the next waiting order if one exists. */
    public Optional<LaundryOrder> cancelOrder(int orderId) {
        LaundryOrder o = findOrder(orderId);
        if (o.getStatus() != OrderStatus.REQUESTED) {
            throw new InvalidOrderException("Only orders at REQUESTED stage can be cancelled");
        }
        Optional<LaundryOrder> promoted = slotManager.release(o);
        orders.remove(o);
        try {
            orderDao.delete(o.getOrderId());
            if (promoted.isPresent()) {
                orderDao.updateSlotConfirmed(promoted.get().getOrderId(), true);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not update cancellation", e);
        }
        return promoted;
    }
 
    public int queuePosition(LaundryOrder o) {
        return slotManager.queuePosition(o);
    }
 
    public int waitingCount() {
        return slotManager.waitingCount();
    }
 
    // ---------------- reports (Streams) ----------------
    public List<LaundryOrder> residentHistory(int residentId) {
        findResident(residentId);
        return orders.stream()
                .filter(o -> o.getResidentId() == residentId)
                .sorted(Comparator.comparing(LaundryOrder::getPickupDate)
                        .thenComparingInt(LaundryOrder::getOrderId))
                .collect(Collectors.toList());
    }
 
    public double totalCharges(int residentId) {
        return orders.stream()
                .filter(o -> o.getResidentId() == residentId)
                .mapToDouble(LaundryOrder::getCharge)
                .sum();
    }
 
    public List<LaundryOrder> pendingOrders() {
        return orders.stream()
                .filter(o -> o.getStatus() != OrderStatus.DELIVERED)
                .sorted(Comparator.comparing(LaundryOrder::getPickupDate)
                        .thenComparingInt(LaundryOrder::getOrderId))
                .collect(Collectors.toList());
    }
 
    public Map<LocalDate, Long> dailyWorkload() {
        return orders.stream()
                .collect(Collectors.groupingBy(LaundryOrder::getPickupDate,
                        TreeMap::new, Collectors.counting()));
    }
 
    public Map<LocalDate, Integer> dailyGarments() {
        return orders.stream()
                .collect(Collectors.groupingBy(LaundryOrder::getPickupDate,
                        TreeMap::new, Collectors.summingInt(LaundryOrder::getGarmentQty)));
    }
 
    public Map<TimeSlot, Long> slotWorkload(LocalDate date) {
        return orders.stream()
                .filter(o -> o.getPickupDate().equals(date) && o.isSlotConfirmed())
                .collect(Collectors.groupingBy(LaundryOrder::getSlot,
                        () -> new java.util.EnumMap<>(TimeSlot.class), Collectors.counting()));
    }
 
    public Map<Integer, Double> chargePerResident() {
        return orders.stream()
                .collect(Collectors.groupingBy(LaundryOrder::getResidentId,
                        TreeMap::new, Collectors.summingDouble(LaundryOrder::getCharge)));
    }
}
 
