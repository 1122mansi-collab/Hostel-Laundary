package test;
import dao.OrderDao;
import java.util.ArrayList;
import java.util.List;
import model.LaundryOrder;
import model.OrderStatus;
 
/** Test double: stores orders in a list and assigns incrementing IDs. */
public class InMemoryOrderDao implements OrderDao {
    private final List<LaundryOrder> data = new ArrayList<>();
    private int nextId = 1;
 
    @Override public void save(LaundryOrder o) { o.setOrderId(nextId++); data.add(o); }
    @Override public void updateStatus(int id, OrderStatus s) { }
    @Override public void updateSlotConfirmed(int id, boolean c) { }
    @Override public void delete(int id) { data.removeIf(o -> o.getOrderId() == id); }
    @Override public List<LaundryOrder> findAll() { return new ArrayList<>(data); }
}

