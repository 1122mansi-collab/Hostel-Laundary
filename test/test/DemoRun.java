package test;
import app.MenuHandler;
import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.Scanner;
import service.LaundryService;
 
/** Runs the real MenuHandler against in-memory DAOs with scripted input to capture sample output. */
public class DemoRun {
    public static void main(String[] args) {
        String d = LocalDate.now().plusDays(1).toString();
        String[] lines = {
            "1", "Anita Sharma", "B-214", "PREMIUM", "MORNING",
            "1", "Rahul Verma", "B-118", "STANDARD", "EVENING",
            "2", "101", "WASH_IRON", "10", d, "MORNING",
            "2", "102", "WASH_FOLD", "8", d, "MORNING",
            "2", "102", "WASH_FOLD", "8", d, "MORNING",
            "2", "102", "WASH_FOLD", "8", d, "MORNING",
            "2", "102", "WASH_FOLD", "8", d, "MORNING",
            "2", "102", "DRY_CLEAN", "2", d, "MORNING",
            "4", "1", "4", "1", "4", "1", "4", "1", "4", "1",
            "3", "2",
            "2", "101", "WASH_FOLD", "0",
            "2", "999", "WASH_FOLD", "5", d, "EVENING",
            "1", "Test User", "214",
            "5", "101",
            "6",
            "7",
            "8"
        };
        String input = String.join("\n", lines) + "\n";
        LaundryService svc = new LaundryService(new InMemoryResidentDao(), new InMemoryOrderDao());
        MenuHandler menu = new MenuHandler(svc, new Scanner(new ByteArrayInputStream(input.getBytes())));
        menu.setEchoInput(true);
        menu.run();
    }
}
