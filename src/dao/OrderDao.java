package dao;
 
import java.sql.SQLException;
import java.util.List;
import model.LaundryOrder;
import model.OrderStatus;
 
/** Database operations for laundry orders. */
public interface OrderDao {
    void save(LaundryOrder order) throws SQLException;
    void updateStatus(int orderId, OrderStatus status) throws SQLException;
    void updateSlotConfirmed(int orderId, boolean confirmed) throws SQLException;
    void delete(int orderId) throws SQLException;
    List<LaundryOrder> findAll() throws SQLException;
}
