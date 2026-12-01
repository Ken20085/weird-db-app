package view;

import model.*;
import dao.*;
import controller.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class CliView {
    private final Scanner scanner;
    public CliView() {
        this.scanner = new Scanner(System.in);
    }
    public void showMessage(String message) {
        System.out.println(message);
    }
    public void showError(String error) {
        System.out.println("[ERROR] " + error);
    }

    public void showMainMenu(AppController.Role role) {
        String roleLabel = (role != null) ? role.name() : "UNKNOWN";
        System.out.println("\n=== TRIP MANAGEMENT ===");
        System.out.println("Logged in as: " + roleLabel);
        System.out.println("1. Travelers");
        System.out.println("2. Trips");
        System.out.println("3. Itinerary");
        System.out.println("4. Expenses");
        if (role.equals(AppController.Role.ADMIN)) {
            System.out.println("5. Admin Options");
        }
        System.out.println("0. Exit");
    }

    public void showLoginMenu()
    {
        System.out.println("\n=== LOG IN ===");
        System.out.println("1. Traveler");
        System.out.println("2. Admin");
        System.out.println("0. Exit");
    }

    public void printTravelerMenu(AppController.Role role) {
        System.out.println("\n--- Traveler Menu ---");
        System.out.println("1. Add Traveler");
        System.out.println("2. View Travelers");
        if (role.equals(AppController.Role.ADMIN)) {
            System.out.println("3. Update Traveler");
            System.out.println("4. Delete Traveler");
        }
        System.out.println("0. Back to Main Menu");
    }

    public void printAddTravelerMenu() {
        System.out.println("\n--- Add Traveler ---");
        System.out.println("1. Add Traveler");
        System.out.println("0. Go back");
    }

    public void printUpdateTravelerMenu() {
        System.out.println("\n--- Update Traveler ---");
        System.out.println("1. Update Traveler");
        System.out.println("0. Go back");
    }

    public void printDeleteTravelerMenu() {
        System.out.println("\n--- Delete Traveler ---");
        System.out.println("1. Delete Traveler");
        System.out.println("0. Go back");
    }

    public void printViewTravelersMenu() {
        System.out.println("\n--- View Travelers ---");
        System.out.println("1. View Travelers");
        System.out.println("0. Go back");
    }

    public void printTripMenu(AppController.Role role)
    {
        System.out.println("\n--- Trip Menu ---");
        System.out.println("1. View All Trips");
        System.out.println("2. View A Traveler's Trips");
        System.out.println("3. Add Trip");

//        if (role .equals(Role.ADMIN)) {
        System.out.println("4. Delete Trip");
        System.out.println("5. Search by Trip Id");
//        }
        System.out.println("0. Back to Main Menu");
    }

    public void printAdminMenu() {
        System.out.println("\n--- Admin Options ---");
        System.out.println("1. Sales report");
        System.out.println("2. Most popular tourist destinations report");
        System.out.println("3. Average Spending Report (Completed Plans)");
        System.out.println("4. Peak period report");
        System.out.println("0. Back to Main Menu");
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int readInt(String prompt) {
        int value = 0;
        boolean valid = false;
        while (!valid) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                value = Integer.parseInt(input);
                valid = true;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
        return value;
    }

    public BigDecimal readBigDecimal(String prompt) {
        BigDecimal value = BigDecimal.ZERO;
        boolean valid = false;
        while (!valid) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                value = new BigDecimal(input);
                valid = true;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid decimal amount (e.g., 1500.00).");
            }
        }
        return value;
    }

    public LocalDate readLocalDate(String prompt) {
        LocalDate date = null;
        boolean valid = false;
        while (!valid) {
            System.out.print(prompt + " (YYYY-MM-DD): ");
            String input = scanner.nextLine().trim();
            try {
                date = LocalDate.parse(input);
                valid = true;
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use YYYY-MM-DD.");
            }
        }
        return date;
    }

//    public LocalTime readLocalTime(String prompt) {
//        LocalTime time = null;
//        boolean valid = false;
//        while (!valid) {
//            System.out.print(prompt + " (HH:MM): ");
//            String input = scanner.nextLine().trim();
//            try {
//                time = LocalTime.parse(input);
//                valid = true;
//            } catch (DateTimeParseException e) {
//                System.out.println("Invalid time format. Use HH:MM (24-hour).");
//            }
//        }
//        return time;
//    }

    public void printTravelers(List<Traveler> travelers) {
        if (travelers == null || travelers.isEmpty()) {
            System.out.println("No travelers found.");
            return;
        }
        System.out.println("\n--- Travelers ---");
        for (Traveler t : travelers) {
            System.out.printf("#%d | %s %s | %s | %s | Emg: %s%n",
                    t.getTravelerId(),
                    t.getFirstName(),
                    t.getLastName(),
                    t.getContactNumber(),
                    t.getEmail(),
                    t.getEmergencyContactNumber());
        }
    }

    public void printTrips(List<Trip> trips) {
        if (trips == null || trips.isEmpty()) {
            System.out.println("No trips found.");
            return;
        }
        System.out.println("\n--- Trips ---");
        for (Trip trip : trips) {
            System.out.printf("#%d | [Travelers %s] %s -> %s (%s to %s) | %s | Pax: %d%n",
                    trip.getTripId(),
                    trip.getTravelerIds(),
                    trip.getTitle(),
                    trip.getDestination(),
                    trip.getStartDate(),
                    trip.getEndDate(),
                    trip.getAccommodation(),
                    trip.getNumOfPax());
        }
    }

    public void printTrip(Trip trip)
    {
        if (trip == null) return;

        System.out.printf("#%d | [Travelers %s] %s -> %s (%s to %s) | %s | Pax: %d%n",
        trip.getTripId(),
        trip.getTravelerIds(),
        trip.getTitle(),
        trip.getDestination(),
        trip.getStartDate(),
        trip.getEndDate(),
        trip.getAccommodation(),
        trip.getNumOfPax());
    }

//    public void printItinerary(List<ItineraryItem> items) {
//        if (items == null || items.isEmpty()) {
//            System.out.println("No itinerary items found.");
//            return;
//        }
//        System.out.println("\n--- Itinerary ---");
//        for (ItineraryItem item : items) {
//            System.out.printf("#%d | Day %d | %s-%s | %s (%s) @ %s | Cost: %s | %s%n",
//                    item.getItineraryId(),
//                    item.getDay(),
//                    item.getStartTime(),
//                    item.getEndTime(),
//                    item.getActivityName(),
//                    item.getActivityType(),
//                    item.getLocation(),
//                    item.getCost(),
//                    item.getDescription());
//        }
//    }

    public void printExpenses(List<Expense> expenses) {
        if (expenses == null || expenses.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }
        System.out.println("\n--- Expenses ---");
        for (Expense e : expenses) {
            System.out.printf("#%d | %s (Type #%d) | Due: %s | Amt: %s | Tax: %s | Total: %s%n",
                    e.getExpenseId(),
                    e.getExpenseName(),
                    e.getExpenseTypeId(),
                    e.getDeadline(),
                    e.getAmount(),
                    e.getTax(),
                    e.getTotal());
        }
    }

    public void printExpenseRefs(List<ExpenseRef> refs) {
        if (refs == null || refs.isEmpty()) {
            System.out.println("No expense types found.");
            return;
        }
        System.out.println("\n--- Expense Types ---");
        for (ExpenseRef r : refs) {
            System.out.printf("#%d | %s [%s] | Default: %s | %s%n",
                    r.getExpenseTypeId(),
                    r.getExpenseName(),
                    r.getCategory(),
                    r.getDefaultCost(),
                    r.getDescription());
        }
    }

    public void printAverageSpendingReport(
            LocalDate asOfDate,
            int completedTripCount,
            BigDecimal totalRevenue,
            BigDecimal averageRevenuePerCompletedPlan,
            List<String> tripBreakdownLines) {

        System.out.println("\n=== AVERAGE SPENDING REPORT (COMPLETED PLANS) ===");
        System.out.println("As of Date: " + asOfDate);
        System.out.println("Completed Itinerary Plans: " + completedTripCount);
        System.out.printf("Total Revenue Across Completed Plans: %s%n", totalRevenue);
        System.out.printf("Average Revenue per Completed Plan: %s%n", averageRevenuePerCompletedPlan);

        if (tripBreakdownLines != null && !tripBreakdownLines.isEmpty()) {
            System.out.println("\n--- Completed Trip Breakdown ---");
            for (String line : tripBreakdownLines) {
                System.out.println(line);
            }
        }
    }

    public void close() {
        scanner.close();
    }
}
