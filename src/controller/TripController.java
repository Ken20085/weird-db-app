package controller;

import dao.ExpenseDAO;
import dao.ItineraryDAO;
import dao.TravelerDAO;
import dao.TripDAO;
import model.Expense;
import model.ExpenseRef;
import model.ItineraryItem;
import model.Traveler;
import model.Trip;
import view.CliView;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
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
    }

    public void handleTravelManagementMenu() throws SQLException {
        List<Trip> trips = getAllTrips();
        if (trips.isEmpty()) {
            System.out.println("No trips found. Create a trip first.");
            return;
        }

        System.out.println("\n=== SELECT A TRIP ===");
        for (Trip t : trips) {
            System.out.printf("[%d] %s - %s (%s to %s)%n",
                    t.getTripId(), t.getTitle(), t.getDestination(),
                    t.getStartDate(), t.getEndDate());
        }
        int tripId = view.readInt("Enter Trip ID (0 to cancel): ");
        if (tripId == 0) return;

        Trip selectedTrip = getTrip(tripId);
        if (selectedTrip == null) {
            view.showError("Trip not found.");
            return;
        }

        while (true) {
            System.out.println("\n=== TRAVEL MANAGEMENT: " + selectedTrip.getTitle() + " ===");
            System.out.println("1. Itinerary (View / Add / Delete Destinations)");
            System.out.println("2. Expenses Breakdown");
            System.out.println("0. Back");

            int choice = view.readInt("Choose an option: ");
            switch (choice) {
                case 1 -> handleItineraryMenu(tripId);
                case 2 -> showExpensesBreakdown(tripId);
                case 0 -> { return; }
                default -> view.showError("Invalid option.");
            }
        }
    }

    public void handleItineraryMenu(int tripId) throws SQLException {
        while (true) {
            List<ItineraryItem> items = getItineraryForTrip(tripId);

            System.out.println("\n=== CURRENT ITINERARY ===");
            if (items.isEmpty()) {
                System.out.println("(No destinations added yet)");
            } else {
                System.out.printf("%-6s %-5s %-13s %-25s %-20s %-10s%n",
                        "CODE", "DAY", "TIME", "ACTIVITY", "LOCATION", "COST");
                for (ItineraryItem item : items) {
                    String timeRange = (item.getStartTime() != null ? item.getStartTime() : "--") +
                            "-" + (item.getEndTime() != null ? item.getEndTime() : "--");
                    System.out.printf("%-6d %-5d %-13s %-25s %-20s %.2f%n",
                            item.getItineraryId(),
                            item.getDay(),
                            timeRange,
                            item.getActivityName(),
                            item.getLocation(),
                            item.getCost() != null ? item.getCost() : BigDecimal.ZERO);
                }
            }

            System.out.println("\n1. Add Destination");
            System.out.println("2. Delete Destination (by Code)");
            System.out.println("0. Back");

            int choice = view.readInt("Choose an option: ");
            switch (choice) {
                case 1 -> addDestination(tripId);
                case 2 -> deleteDestination();
                case 0 -> { return; }
                default -> view.showError("Invalid option.");
            }
        }
    }

    private void addDestination(int tripId) throws SQLException {
        System.out.println("\n--- ADD DESTINATION ---");
        ItineraryItem item = new ItineraryItem();
        item.setTripId(tripId);

        // 1. Validate Day (must be >= 1)
        int day;
        while (true) {
            day = readPositiveInt("Day number (e.g., 1): ");
            if (day >= 1) break;
            view.showError("Day number must be 1 or greater.");
        }
        item.setDay(day);

        // 2. Validate Start & End Times (format, order, and overlap)
        LocalTime startTime = null;
        LocalTime endTime = null;
        while (true) {
            try {
                String startStr = view.readLine("Start time (HH:MM, or leave blank): ").trim();
                startTime = startStr.isBlank() ? null : LocalTime.parse(startStr);

                String endStr = view.readLine("End time (HH:MM, or leave blank): ").trim();
                endTime = endStr.isBlank() ? null : LocalTime.parse(endStr);
            } catch (DateTimeParseException e) {
                view.showError("Invalid time format. Use HH:MM (e.g., 09:30 or 14:00).");
                continue;
            }

            if ((startTime == null) != (endTime == null)) {
                view.showError("Please enter both start and end times, or leave both blank.");
                continue;
            }

            if (startTime != null && !startTime.isBefore(endTime)) {
                view.showError("Start time must be earlier than end time.");
                continue;
            }

            if (startTime != null) {
                ItineraryItem conflict = findOverlappingItem(tripId, day, startTime, endTime);
                if (conflict != null) {
                    view.showError(String.format(
                            "Time overlaps with [%d] %s (%s - %s) on Day %d.",
                            conflict.getItineraryId(),
                            conflict.getActivityName(),
                            conflict.getStartTime(),
                            conflict.getEndTime(),
                            day));
                    continue;
                }
            }
            break;
        }
        item.setStartTime(startTime);
        item.setEndTime(endTime);

        item.setActivityName(readNonBlank("Activity name: "));
        item.setActivityType(view.readLine("Activity type (e.g., Sightseeing, Food): ").trim());
        item.setLocation(readNonBlank("Location / Destination: "));

        BigDecimal cost;
        while (true) {
            String costStr = view.readLine("Estimated cost (e.g., 500.00, or leave blank for 0): ").trim();
            if (costStr.isBlank()) {
                cost = BigDecimal.ZERO;
                break;
            }
            try {
                cost = new BigDecimal(costStr);
                if (cost.compareTo(BigDecimal.ZERO) < 0) {
                    view.showError("Cost cannot be negative.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                view.showError("Invalid number. Enter a valid amount (e.g., 500 or 500.50).");
            }
        }
        item.setCost(cost);

        item.setDescription(view.readLine("Description: ").trim());

        int newId = addItineraryItem(item);
        System.out.println("Destination added! Assigned Code: " + newId);
    }

    private ItineraryItem findOverlappingItem(int tripId, int day, LocalTime newStart, LocalTime newEnd) throws SQLException {
        List<ItineraryItem> existingItems = getItineraryForTrip(tripId);
        for (ItineraryItem existing : existingItems) {
            if (existing.getDay() != day) continue;
            if (existing.getStartTime() == null || existing.getEndTime() == null) continue;

            if (newStart.isBefore(existing.getEndTime()) && existing.getStartTime().isBefore(newEnd)) {
                return existing;
            }
        }
        return null;
    }

    private void deleteDestination() throws SQLException {
        int code = view.readInt("Enter Destination Code (itinerary_id) to delete: ");
        boolean deleted = deleteItineraryItem(code);
        if (deleted) {
            System.out.println("Destination [" + code + "] deleted.");
        } else {
            view.showError("No destination found with code: " + code);
        }
    }

    private void showExpensesBreakdown(int tripId) throws SQLException {
        List<Expense> expenses = getExpensesForTrip(tripId);
        List<ItineraryItem> itineraryItems = getItineraryForTrip(tripId);

        System.out.println("\n=== RECORDED EXPENSES ===");
        if (expenses.isEmpty()) {
            System.out.println("(No recorded expenses)");
        } else {
            System.out.printf("%-6s %-22s %-12s %-10s %-10s %-10s%n",
                    "ID", "EXPENSE", "DEADLINE", "AMOUNT", "TAX", "TOTAL");
            for (Expense e : expenses) {
                System.out.printf("%-6d %-22s %-12s %-10.2f %-10.2f %-10.2f%n",
                        e.getExpenseId(),
                        e.getExpenseName(),
                        e.getDeadline() != null ? e.getDeadline() : "N/A",
                        e.getAmount(),
                        e.getTax(),
                        e.getTotal());
            }
        }

        System.out.println("\n=== ITINERARY ACTIVITY COSTS ===");
        boolean hasItineraryCosts = false;
        System.out.printf("%-6s %-5s %-25s %-20s %-10s%n",
                "CODE", "DAY", "ACTIVITY", "LOCATION", "COST");
        for (ItineraryItem item : itineraryItems) {
            if (item.getCost() != null && item.getCost().compareTo(BigDecimal.ZERO) > 0) {
                hasItineraryCosts = true;
                System.out.printf("%-6d %-5d %-25s %-20s %.2f%n",
                        item.getItineraryId(),
                        item.getDay(),
                        item.getActivityName(),
                        item.getLocation(),
                        item.getCost());
            }
        }
        if (!hasItineraryCosts) {
            System.out.println("(No itinerary costs recorded)");
        }

        BigDecimal expenseTotal = calculateTotalExpenseCost(tripId);
        BigDecimal itineraryTotal = calculateTotalItineraryCost(tripId);
        BigDecimal grandTotal = expenseTotal.add(itineraryTotal);

        System.out.println("--------------------------------------------------------------------");
        System.out.printf("Recorded Expenses Total : %.2f%n", expenseTotal);
        System.out.printf("Itinerary Activities    : %.2f%n", itineraryTotal);
        System.out.printf("GRAND TOTAL             : %.2f%n", grandTotal);
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            String input = view.readLine(prompt).trim();
            try {
                int value = Integer.parseInt(input);
                if (value > 0) return value;
                view.showError("Please enter a positive whole number.");
            } catch (NumberFormatException e) {
                view.showError("Invalid input. Please enter a whole number.");
            }
        }
    }

    private String readNonBlank(String prompt) {
        while (true) {
            String input = view.readLine(prompt).trim();
            if (!input.isBlank()) return input;
            view.showError("This field cannot be blank.");
        }
    }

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
}