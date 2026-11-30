package test;
import dao.ResidentDao;
import java.util.ArrayList;
import java.util.List;
import model.Resident;
 
/** Test double: stores residents in a list instead of MySQL. */
public class InMemoryResidentDao implements ResidentDao {
    private final List<Resident> data = new ArrayList<>();
 
    @Override public void save(Resident r) { data.add(r); }
    @Override public List<Resident> findAll() { return new ArrayList<>(data); }
    @Override public int nextId() { return 101 + data.size(); }
}

