package controller;

import dao.*;
import view.*;
import model.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class TripController {
    private final TravelerDAO travelerDAO;
    private final TripDAO tripDAO;
    private final ItineraryDAO itineraryDAO;
    private final ExpenseDAO expenseDAO;
    private final CliView view;

    public TripController(TravelerDAO travelerDAO, TripDAO tripDAO,
                          ItineraryDAO itineraryDAO, ExpenseDAO expenseDAO,
                          CliView view) {
        this.travelerDAO = travelerDAO;
        this.tripDAO = tripDAO;
        this.itineraryDAO = itineraryDAO;
        this.expenseDAO = expenseDAO;
        this.view = view;

        //System.out.println("adsada");
    }

    // region Traveler

    public int createTraveler(Traveler traveler) throws SQLException {
        return travelerDAO.insert(traveler);
    }

    public Traveler getTraveler(int travelerId) throws SQLException {
        return travelerDAO.findById(travelerId);
    }

    public List<Traveler> getAllTravelers() throws SQLException {
        return travelerDAO.findAll();
    }

    public boolean updateTraveler(Traveler traveler) throws SQLException {
        return travelerDAO.update(traveler);
    }

    public boolean deleteTraveler(int travelerId) throws SQLException {
        return travelerDAO.delete(travelerId);
    }

    // endregion

    // region Trips
    public int createTrip(Trip trip) throws SQLException {
        return tripDAO.insert(trip);
    }

    public Trip getTrip(int tripId) throws SQLException {
        return tripDAO.findById(tripId);
    }

    public List<Trip> getAllTrips() throws SQLException {
        return tripDAO.findAll();
    }

    public List<Trip> getTripsByTraveler(int travelerId) throws SQLException {
        return tripDAO.findByTravelerId(travelerId);
    }

    public boolean updateTrip(Trip trip) throws SQLException {
        return tripDAO.update(trip);
    }

    public boolean deleteTrip(int tripId) throws SQLException {
        return tripDAO.delete(tripId);
    }
    // endregion

    // region Itinerary
    public int addItineraryItem(ItineraryItem item) throws SQLException {
        return itineraryDAO.insert(item);
    }

    public ItineraryItem getItineraryItem(int itineraryId) throws SQLException {
        return itineraryDAO.findById(itineraryId);
    }

    public List<ItineraryItem> getItineraryForTrip(int tripId) throws SQLException {
        return itineraryDAO.findByTripId(tripId);
    }

    public boolean updateItineraryItem(ItineraryItem item) throws SQLException {
        return itineraryDAO.update(item);
    }

    public boolean deleteItineraryItem(int itineraryId) throws SQLException {
        return itineraryDAO.delete(itineraryId);
    }
    // endregion

    // region Expenses & Reference Types
    public int addExpense(Expense expense) throws SQLException {
        return expenseDAO.insert(expense);
    }

    public Expense getExpense(int expenseId) throws SQLException {
        return expenseDAO.findById(expenseId);
    }

    public List<Expense> getExpensesForTrip(int tripId) throws SQLException {
        return expenseDAO.findByTripId(tripId);
    }

    public boolean updateExpense(Expense expense) throws SQLException {
        return expenseDAO.update(expense);
    }

    public boolean deleteExpense(int expenseId) throws SQLException {
        return expenseDAO.delete(expenseId);
    }

    public List<ExpenseRef> getExpenseTypes() throws SQLException {
        return expenseDAO.findAllExpenseRefs();
    }
    // endregion

    // region Aggregations
    public BigDecimal calculateTotalItineraryCost(int tripId) throws SQLException {
        List<ItineraryItem> items = itineraryDAO.findByTripId(tripId);
        BigDecimal total = BigDecimal.ZERO;
        for (ItineraryItem item : items) {
            if (item.getCost() != null) {
                total = total.add(item.getCost());
            }
        }
        return total;
    }

    public BigDecimal calculateTotalExpenseCost(int tripId) throws SQLException {
        List<Expense> expenses = expenseDAO.findByTripId(tripId);
        BigDecimal total = BigDecimal.ZERO;
        for (Expense expense : expenses) {
            total = total.add(expense.getTotal());
        }
        return total;
    }
    // endregion

    // region view

    public int selectMenu(boolean isValid)
    {
        int opt;
        view.showMainMenu();
        System.out.println();

        if (!isValid)
            opt = view.readInt("Invalid choice, pick again: ");
        else
            opt = view.readInt("Pick a choice: ");

        // 0 is exit program
        return opt;
    }

    // 1 = admin, 2 = traveller
    public int login(boolean isValid)
    {
        int opt;
        view.showLoginMenu();
        System.out.println();

        if (!isValid)
            opt = view.readInt("Invalid choice, pick again: ");
        else
            opt = view.readInt("Pick a choice: ");

        return opt;
    }

    public int adminLogin(String password, boolean isValid)
    {
        String opt;
        view.showAdminLoginMenu();
        System.out.println();

        if (!isValid)
            opt = view.readLine("Invalid password, try again: ");
        else
            opt = view.readLine("Enter password: ");
        
        if ( opt.equals("0") == true )
            return 0;
        else if (!(password.equals(opt) == true))
            return -1;
        
        return 1;
    }
    // endregion


}
