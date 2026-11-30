package dao;
 
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.LaundryOrder;
import model.OrderStatus;
import model.ServiceType;
import model.TimeSlot;
import util.DBConnection;
 
/** JDBC implementation of OrderDao (MySQL). */
public class OrderDaoImpl implements OrderDao {
    private static final String INSERT_SQL =
        "INSERT INTO laundry_orders (resident_id, service_type, garment_qty, pickup_date, "
        + "slot, status, slot_confirmed, charge) VALUES (?,?,?,?,?,?,?,?)";
 
    @Override
    public void save(LaundryOrder o) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, o.getResidentId());
            ps.setString(2, o.getServiceType().name());
            ps.setInt(3, o.getGarmentQty());
            ps.setDate(4, java.sql.Date.valueOf(o.getPickupDate()));
            ps.setString(5, o.getSlot().name());
            ps.setString(6, o.getStatus().name());
            ps.setBoolean(7, o.isSlotConfirmed());
            ps.setDouble(8, o.getCharge());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    o.setOrderId(keys.getInt(1));
                }
            }
        }
    }
 
    @Override
    public void updateStatus(int orderId, OrderStatus status) throws SQLException {
        String sql = "UPDATE laundry_orders SET status = ? WHERE order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }
 
    @Override
    public void updateSlotConfirmed(int orderId, boolean confirmed) throws SQLException {
        String sql = "UPDATE laundry_orders SET slot_confirmed = ? WHERE order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, confirmed);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        }
    }
 
    @Override
    public void delete(int orderId) throws SQLException {
        String sql = "DELETE FROM laundry_orders WHERE order_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }
 
    @Override
    public List<LaundryOrder> findAll() throws SQLException {
        List<LaundryOrder> list = new ArrayList<>();
        String sql = "SELECT * FROM laundry_orders ORDER BY order_id";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                LaundryOrder o = new LaundryOrder(rs.getInt("resident_id"),
                        ServiceType.valueOf(rs.getString("service_type")),
                        rs.getInt("garment_qty"),
                        rs.getDate("pickup_date").toLocalDate(),
                        TimeSlot.valueOf(rs.getString("slot")));
                o.setOrderId(rs.getInt("order_id"));
                o.setStatus(OrderStatus.valueOf(rs.getString("status")));
                o.setSlotConfirmed(rs.getBoolean("slot_confirmed"));
                o.setCharge(rs.getDouble("charge"));
                list.add(o);
            }
        }
        return list;
    }
}

