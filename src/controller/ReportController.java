package controller;

import dao.*;
import model.*;
import view.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportController {
    private final TripDAO tripDAO;
    private final ExpenseDAO expenseDAO;
    private final ItineraryDAO itineraryDAO;
    private final CliView view;

    public ReportController(CliView view) {
        this(new TripDAO(), new ExpenseDAO(), new ItineraryDAO(), view);
    }

    public ReportController(TripDAO tripDAO, ExpenseDAO expenseDAO, ItineraryDAO itineraryDAO, CliView view) {
        this.tripDAO = tripDAO;
        this.expenseDAO = expenseDAO;
        this.itineraryDAO = itineraryDAO;
        this.view = view;
    }

    // region Average Spending Report
    public void showAverageSpendingReport(AppController.Role role) {
        showAverageSpendingReport(role, LocalDate.now());
    }

    public void showAverageSpendingReport(AppController.Role role, LocalDate asOfDate) {
        if (role != AppController.Role.ADMIN) {
            view.showError("Unauthorized access: Admin privileges required.");
            return;
        }

        try {
            List<Trip> allTrips = tripDAO.findAll();
            int completedCount = 0;
            BigDecimal totalCompletedRevenue = BigDecimal.ZERO;
            List<String> breakdown = new ArrayList<>();

            for (Trip trip : allTrips) {
                if (!isCompletedPlan(trip, asOfDate)) {
                    continue;
                }

                BigDecimal expenseTotal = sumExpensesForTrip(trip.getTripId());
                BigDecimal itineraryCostTotal = sumItineraryCostsForTrip(trip.getTripId());
                BigDecimal tripRevenue = expenseTotal.add(itineraryCostTotal);

                completedCount++;
                totalCompletedRevenue = totalCompletedRevenue.add(tripRevenue);

                String avgPerPaxText = "N/A";
                if (trip.getNumOfPax() > 0) {
                    BigDecimal perPax = tripRevenue.divide(
                            BigDecimal.valueOf(trip.getNumOfPax()), 2, RoundingMode.HALF_UP);
                    avgPerPaxText = perPax.toPlainString();
                }

                breakdown.add(String.format(
                        "#%d | %s (%s) | End: %s | Expenses: %s | Itinerary: %s | Total: %s | Per Pax: %s",
                        trip.getTripId(),
                        trip.getTitle(),
                        trip.getDestination(),
                        trip.getEndDate(),
                        expenseTotal.setScale(2, RoundingMode.HALF_UP),
                        itineraryCostTotal.setScale(2, RoundingMode.HALF_UP),
                        tripRevenue.setScale(2, RoundingMode.HALF_UP),
                        avgPerPaxText
                ));
            }

            BigDecimal averagePerPlan = BigDecimal.ZERO;
            if (completedCount > 0) {
                averagePerPlan = totalCompletedRevenue.divide(
                        BigDecimal.valueOf(completedCount), 2, RoundingMode.HALF_UP);
            }

            view.printAverageSpendingReport(
                    asOfDate,
                    completedCount,
                    totalCompletedRevenue.setScale(2, RoundingMode.HALF_UP),
                    averagePerPlan,
                    breakdown
            );
        } catch (SQLException e) {
            view.showError("Failed to generate average spending report: " + e.getMessage());
        }
    }

    private boolean isCompletedPlan(Trip trip, LocalDate asOfDate) {
        if (trip == null || trip.getEndDate() == null || asOfDate == null) {
            return false;
        }
        return !trip.getEndDate().isAfter(asOfDate);
    }

    private BigDecimal sumExpensesForTrip(int tripId) throws SQLException {
        List<Expense> expenses = expenseDAO.findByTripId(tripId);
        BigDecimal sum = BigDecimal.ZERO;
        for (Expense e : expenses) {
            BigDecimal amount = e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO;
            BigDecimal tax = e.getTax() != null ? e.getTax() : BigDecimal.ZERO;
            sum = sum.add(amount).add(tax);
        }
        return sum;
    }

    private BigDecimal sumItineraryCostsForTrip(int tripId) throws SQLException {
        List<ItineraryItem> items = itineraryDAO.findByTripId(tripId);
        BigDecimal sum = BigDecimal.ZERO;
        for (ItineraryItem item : items) {
            if (item.getCost() != null) {
                sum = sum.add(item.getCost());
            }
        }
        return sum;
    }
    // endregion
}
