package dao;
 
import java.sql.SQLException;
import java.util.List;
import model.Resident;
 
/** Database operations for residents. */
public interface ResidentDao {
    void save(Resident resident) throws SQLException;
    List<Resident> findAll() throws SQLException;
    int nextId() throws SQLException;
}
