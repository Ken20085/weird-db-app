import controller.AppController;
import controller.TripController;
import controller.ReportController;
import dao.ExpenseDAO;
import dao.ItineraryDAO;
import dao.TravelerDAO;
import dao.TripDAO;
import view.CliView;

import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {

        // View of MVC loading
        CliView view = new CliView();

        // DAO loading
        TravelerDAO travelerDAO = new TravelerDAO();
        ExpenseDAO expenseDAO = new ExpenseDAO();
        TripDAO tripDAO = new TripDAO();
        ItineraryDAO itineraryDAO = new ItineraryDAO();

        // Support Controllers
        TripController tripController = new TripController(
                travelerDAO,
                tripDAO,
                itineraryDAO,
                expenseDAO
        );
        ReportController reportController = new ReportController(view);

        // Main App Running Controller
        AppController appController = new AppController(view, tripController, reportController);
        appController.runProgram();
    }
}
