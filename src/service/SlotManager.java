package service;
 
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import model.LaundryOrder;
 
/** Controls daily slot capacity (HashMap) and keeps the FIFO waiting list (Queue). */
public class SlotManager {
    public static final int SLOT_CAPACITY = 5;                 // 3 slots x 5 = 15 pickups per day
 
    private final Map<String, Integer> bookedCount = new HashMap<>();
    private final Queue<LaundryOrder> waitingQueue = new LinkedList<>();
 
    private String key(LaundryOrder o) {
        return o.getPickupDate() + "|" + o.getSlot();
    }
 
    /** Confirms the slot if capacity is free, otherwise queues the order. */
    public boolean allocate(LaundryOrder order) {
        String k = key(order);
        int used = bookedCount.getOrDefault(k, 0);
        if (used < SLOT_CAPACITY) {
            bookedCount.put(k, used + 1);
            order.setSlotConfirmed(true);
            return true;
        }
        order.setSlotConfirmed(false);
        waitingQueue.offer(order);
        return false;
    }
 
    /** Frees the cancelled order's slot and promotes the first waiting order for the same slot. */
    public Optional<LaundryOrder> release(LaundryOrder cancelled) {
        String k = key(cancelled);
        if (cancelled.isSlotConfirmed()) {
            bookedCount.merge(k, -1, Integer::sum);
        } else {
            waitingQueue.remove(cancelled);
            return Optional.empty();
        }
        Iterator<LaundryOrder> it = waitingQueue.iterator();
        while (it.hasNext()) {
            LaundryOrder waiting = it.next();
            if (key(waiting).equals(k)) {
                it.remove();
                allocate(waiting);
                return Optional.of(waiting);
            }
        }
        return Optional.empty();
    }
 
    /** Rebuilds counters and the queue for an order loaded from the database. */
    public void restore(LaundryOrder o) {
        if (o.isSlotConfirmed()) {
            bookedCount.merge(key(o), 1, Integer::sum);
        } else if (o.getStatus() == model.OrderStatus.REQUESTED) {
            waitingQueue.offer(o);
        }
    }
 
    public int bookedCount(LaundryOrder o) {
        return bookedCount.getOrDefault(key(o), 0);
    }
 
    public int waitingCount() {
        return waitingQueue.size();
    }
 
    /** Position (1-based) in the waiting queue, or 0 if not waiting. */
    public int queuePosition(LaundryOrder o) {
        int pos = 1;
        for (LaundryOrder w : waitingQueue) {
            if (w == o) {
                return pos;
            }
            pos++;
        }
        return 0;
    }
}
