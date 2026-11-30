package dao;
 
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Resident;
import model.ResidentCategory;
import model.TimeSlot;
import util.DBConnection;
 
/** JDBC implementation of ResidentDao (MySQL). */
public class ResidentDaoImpl implements ResidentDao {
    private static final String INSERT_SQL =
        "INSERT INTO residents (resident_id, name, room_no, category, preferred_slot) VALUES (?,?,?,?,?)";
 
    @Override
    public void save(Resident r) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {
            ps.setInt(1, r.getId());
            ps.setString(2, r.getName());
            ps.setString(3, r.getRoomNo());
            ps.setString(4, r.getCategory().name());
            ps.setString(5, r.getPreferredSlot().name());
            ps.executeUpdate();
        }
    }
 
    @Override
    public List<Resident> findAll() throws SQLException {
        List<Resident> list = new ArrayList<>();
        String sql = "SELECT resident_id, name, room_no, category, preferred_slot FROM residents";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Resident(rs.getInt("resident_id"), rs.getString("name"),
                        rs.getString("room_no"),
                        ResidentCategory.valueOf(rs.getString("category")),
                        TimeSlot.valueOf(rs.getString("preferred_slot"))));
            }
        }
        return list;
    }
 
    @Override
    public int nextId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(resident_id), 100) + 1 FROM residents";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 101;
        }
    }
}
