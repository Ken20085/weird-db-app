package controller;

import model.AppModel;
import view.CliView;
import java.sql.SQLException;

public class AppController {
    private static final String ADMIN_PASSWORD = "admin123";
    private final CliView view;
    private AppModel appModel = new AppModel();
    public enum Role {
        TRAVELER, ADMIN
    }

    private final TripController tripController;
    private final ReportController reportController;

    public AppController(CliView view) {
        this.view = view;
        this.tripController = new TripController(
                new dao.TravelerDAO(),
                new dao.TripDAO(),
                new dao.ItineraryDAO(),
                new dao.ExpenseDAO(),
                view
        );
        this.reportController = new ReportController(view);
    }
    public void runProgram() throws SQLException {
        while (true) {
            Role role = login();
            if (role == null) {
                return;
            }

            switch (selectMainMenu(role)){
                case 1:
                    appModel.handleTravelers(role);
                    break;
                case 2:
                    // Handle Trips
                    break;
                case 3:
                    tripController.handleTravelManagementMenu();
                    break;
                case 4:
                    // Handle Expenses
                    break;
                case 5:
                    if (role.equals(Role.ADMIN)) {
                        reportController.showMonthlySalesReport();
                        break;
                    }
                    System.out.println("Unauthorized access.");
                    break;
                default:
                    break;
            }
        }
    }

    private Role login() {
        while (true) {
            view.showLoginMenu();
            int choice = view.readInt("Choose an option: ");

            if (choice == 0) {
                return null;
            }
            if (choice == 1) {
                return Role.TRAVELER;
            }
            if (choice == 2) {
                while (true) {
                    String password = view.readLine("Enter admin password (0 to go back): ");
                    if ("0".equals(password)) {
                        break;
                    }
                    if (ADMIN_PASSWORD.equals(password)) {
                        return Role.ADMIN;
                    }
                    view.showError("Incorrect password.");
                }
                continue;
            }

            view.showError("Choose 0, 1, or 2.");
        }
    }

    private int selectMainMenu(Role role) {
        view.showMainMenu(role);
        int choice = view.readInt("Choose an option: ");
        if (choice < 0 || choice > 5) {
            view.showError("Choose 0 through 5.");
        }
        return choice;
    }
}
