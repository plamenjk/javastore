import model.*;
import service.Store;
import gui.StoreGUI;
import java.time.LocalDateTime;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Store store = new Store();
        // Initialize sample data...
        StoreGUI.launchGUI(store);
    }
}
