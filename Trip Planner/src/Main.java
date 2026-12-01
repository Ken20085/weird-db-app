import controller.AppController;
import controller.ExpensesController;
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

        /*
        NOTE BEFORE RUNNING!!!

        PLEASE FOLLOW THESE STEPS:
        1. Go to config/DatabaseConfig.java
        2. In the line that says private static final String password, please put your sql password
        3. Save the java file

        THE SQL THING WILL NOT WORK WHEN PASSWORD IS NOT CONFIGURED
         */

        // View of MVC loading
        CliView view = new CliView();

        // DAO loading
        TravelerDAO travelerDAO = new TravelerDAO();
        AppController appController = getAppController(travelerDAO, view);
        appController.runProgram();

        view.close();
        System.out.println("Program terminated. Have a nice day!");
    }

    private static AppController getAppController(TravelerDAO travelerDAO, CliView view) {
        ExpenseDAO expenseDAO = new ExpenseDAO();
        TripDAO tripDAO = new TripDAO();
        ItineraryDAO itineraryDAO = new ItineraryDAO();

        // Support Controllers
        TripController tripController = new TripController(
                travelerDAO,
                tripDAO,
                itineraryDAO,
                expenseDAO,
                view
        );
        ReportController reportController = new ReportController(view);
        ExpensesController expensesController = new ExpensesController(
                expenseDAO,
                tripDAO,
                view
        );

        // Main App Running Controller
        return new AppController(
                view,
                tripController,
                reportController,
                expensesController,
                travelerDAO);
    }
}
