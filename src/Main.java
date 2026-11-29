import controller.*;
import dao.*;
import view.*;

public class Main {
    public static void main(String[] args) {
        TravelerDAO travelerDAO = new TravelerDAO();
        TripDAO tripDAO = new TripDAO();
        ItineraryDAO itineraryDAO = new ItineraryDAO();
        ExpenseDAO expenseDAO = new ExpenseDAO();

        CliView view = new CliView();
        TripController controller = new TripController(
                travelerDAO, tripDAO, itineraryDAO, expenseDAO, view
        );

        AppController appController = new AppController(controller);

//        view.setController(controller);
//        view.start();
    }
}
