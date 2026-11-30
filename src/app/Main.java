package app;
 
import dao.OrderDaoImpl;
import dao.ResidentDaoImpl;
import exception.DataAccessException;
import java.util.Scanner;
import service.LaundryService;
 
/** Entry point of the Hostel Laundry Pickup Scheduler. */
public class Main {
    public static void main(String[] args) {
        LaundryService service = new LaundryService(new ResidentDaoImpl(), new OrderDaoImpl());
        try {
            service.loadFromDatabase();
        } catch (DataAccessException e) {
            System.out.println("Could not connect to the database: " + e.getMessage());
            System.out.println("Check util/DBConnection.java and that MySQL is running.");
            return;
        }
        try (Scanner in = new Scanner(System.in)) {
            new MenuHandler(service, in).run();
        }
    }
}
