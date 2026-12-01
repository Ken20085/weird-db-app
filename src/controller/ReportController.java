package controller;

import dao.ExpenseDAO;
import dao.ItineraryDAO;
import dao.TripDAO;
import model.Expense;
import model.ItineraryItem;
import model.Trip;
import view.CliView;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class ReportController {
    private final TripDAO tripDAO;
    private final ItineraryDAO itineraryDAO;
    private final ExpenseDAO expenseDAO;
    private final CliView view;

    public ReportController(TripDAO tripDAO, ItineraryDAO itineraryDAO, ExpenseDAO expenseDAO, CliView view) {
        this.tripDAO = tripDAO;
        this.itineraryDAO = itineraryDAO;
        this.expenseDAO = expenseDAO;
        this.view = view;
    }

    public void handleReportMenu() {
        while (true) {
            try {
                System.out.println("\n--- Reports Menu ---");
                System.out.println("1. Sales Report (Revenue by Itinerary Plan & Month)");
                System.out.println("2. Popular Destinations Report");
                System.out.println("0. Back to Main Menu");

                int choice = view.readInt("Choose an option: ");
                switch (choice) {
                    case 1 -> generateSalesReport();
                    case 2 -> generatePopularDestinationsReport();
                    case 0 -> {
                        return;
                    }
                    default -> view.showError("Invalid option. Please try again.");
                }
            } catch (SQLException e) {
                view.showError("Database error while generating report: " + e.getMessage());
            }
        }
    }

    public void generateSalesReport() throws SQLException {
        List<Trip> trips = tripDAO.findAll();
        if (trips == null || trips.isEmpty()) {
            view.showMessage("\n=== SALES REPORT ===");
            view.showMessage("No itinerary plans found.");
            return;
        }

        List<PlanRevenueSummary> summaries = new ArrayList<>();
        Map<YearMonth, BigDecimal> monthlyTotals = new TreeMap<>();
        BigDecimal unscheduledMonthTotal = BigDecimal.ZERO;
        BigDecimal overallTotal = BigDecimal.ZERO;

        for (Trip trip : trips) {
            List<ItineraryItem> items = itineraryDAO.findByTripId(trip.getTripId());
            BigDecimal itineraryRevenue = BigDecimal.ZERO;
            if (items != null) {
                for (ItineraryItem item : items) {
                    if (item.getCost() != null) {
                        itineraryRevenue = itineraryRevenue.add(item.getCost());
                    }
                }
            }

            List<Expense> expenses = expenseDAO.findByTripId(trip.getTripId());
            BigDecimal expenseRevenue = BigDecimal.ZERO;
            LocalDate earliestDeadline = null;
            if (expenses != null) {
                for (Expense expense : expenses) {
                    expenseRevenue = expenseRevenue.add(expense.getTotal());
                    LocalDate deadline = expense.getDeadline();
                    if (deadline != null && (earliestDeadline == null || deadline.isBefore(earliestDeadline))) {
                        earliestDeadline = deadline;
                    }
                }
            }

            BigDecimal planTotal = itineraryRevenue.add(expenseRevenue);
            YearMonth monthKey = resolveMonth(trip, earliestDeadline);

            summaries.add(new PlanRevenueSummary(
                    trip.getTripId(),
                    trip.getTitle() != null ? trip.getTitle() : "",
                    trip.getDestination() != null ? trip.getDestination() : "",
                    monthKey,
                    itineraryRevenue,
                    expenseRevenue,
                    planTotal
            ));

            if (monthKey != null) {
                monthlyTotals.put(monthKey, monthlyTotals.getOrDefault(monthKey, BigDecimal.ZERO).add(planTotal));
            } else {
                unscheduledMonthTotal = unscheduledMonthTotal.add(planTotal);
            }

            overallTotal = overallTotal.add(planTotal);
        }

        summaries.sort(Comparator
                .comparing((PlanRevenueSummary s) -> s.monthKey, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparingInt(s -> s.tripId));

        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

        System.out.println("\n==========================================================================================");
        System.out.println("                                       SALES REPORT");
        System.out.println("==========================================================================================");
        System.out.println("\n--- Revenue per Itinerary Plan ---");
        System.out.printf("%-6s %-24s %-16s %-14s %-14s %-14s%n",
                "ID", "ITINERARY PLAN", "MONTH", "ITINERARY", "EXPENSES", "TOTAL REV");
        System.out.println("------------------------------------------------------------------------------------------");

        for (PlanRevenueSummary s : summaries) {
            String monthLabel = s.monthKey != null ? s.monthKey.format(monthFormatter) : "Unscheduled";
            System.out.printf("%-6d %-24s %-16s %14.2f %14.2f %14.2f%n",
                    s.tripId,
                    truncate(s.title, 24),
                    truncate(monthLabel, 16),
                    s.itineraryRevenue,
                    s.expenseRevenue,
                    s.totalRevenue);
        }

        System.out.println("\n--- Total Overall Revenue by Month ---");
        System.out.printf("%-20s %-18s%n", "MONTH", "TOTAL REVENUE");
        System.out.println("----------------------------------------");

        Map<String, BigDecimal> displayMonthTotals = new LinkedHashMap<>();
        for (Map.Entry<YearMonth, BigDecimal> entry : monthlyTotals.entrySet()) {
            displayMonthTotals.put(entry.getKey().format(monthFormatter), entry.getValue());
        }
        if (unscheduledMonthTotal.compareTo(BigDecimal.ZERO) > 0 || displayMonthTotals.isEmpty()) {
            displayMonthTotals.put("Unscheduled", unscheduledMonthTotal);
        }

        for (Map.Entry<String, BigDecimal> entry : displayMonthTotals.entrySet()) {
            System.out.printf("%-20s %18.2f%n", entry.getKey(), entry.getValue());
        }

        System.out.println("==========================================================================================");
        System.out.printf("%-68s %18.2f%n", "OVERALL TOTAL REVENUE", overallTotal);
        System.out.println("==========================================================================================");
    }

    private void generatePopularDestinationsReport() throws SQLException {
        List<Trip> trips = tripDAO.findAll();
        if (trips == null || trips.isEmpty()) {
            view.showMessage("\n=== POPULAR DESTINATIONS REPORT ===");
            view.showMessage("No trips found.");
            return;
        }

        Map<String, Integer> destinationCounts = new TreeMap<>();
        for (Trip trip : trips) {
            String destination = trip.getDestination();
            if (destination != null && !destination.isBlank()) {
                destinationCounts.put(destination, destinationCounts.getOrDefault(destination, 0) + 1);
            }
        }

        System.out.println("\n--- Popular Destinations ---");
        System.out.printf("%-30s %-10s%n", "DESTINATION", "TRIP COUNT");
        System.out.println("----------------------------------------");

        for (Map.Entry<String, Integer> entry : destinationCounts.entrySet()) {
            System.out.printf("%-30s %10d%n", entry.getKey(), entry.getValue());
        }
    }

    private YearMonth resolveMonth(Trip trip, LocalDate fallbackDeadline) {
        if (trip.getStartDate() != null) {
            return YearMonth.from(trip.getStartDate());
        }
        if (trip.getEndDate() != null) {
            return YearMonth.from(trip.getEndDate());
        }
        if (fallbackDeadline != null) {
            return YearMonth.from(fallbackDeadline);
        }
        return null;
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxLength) {
            return value;
        }
        if (maxLength <= 3) {
            return value.substring(0, maxLength);
        }
        return value.substring(0, maxLength - 3) + "...";
    }

    private static class PlanRevenueSummary {
        private final int tripId;
        private final String title;
        private final String destination;
        private final YearMonth monthKey;
        private final BigDecimal itineraryRevenue;
        private final BigDecimal expenseRevenue;
        private final BigDecimal totalRevenue;

        private PlanRevenueSummary(int tripId,
                                   String title,
                                   String destination,
                                   YearMonth monthKey,
                                   BigDecimal itineraryRevenue,
                                   BigDecimal expenseRevenue,
                                   BigDecimal totalRevenue) {
            this.tripId = tripId;
            this.title = title;
            this.destination = destination;
            this.monthKey = monthKey;
            this.itineraryRevenue = itineraryRevenue;
            this.expenseRevenue = expenseRevenue;
            this.totalRevenue = totalRevenue;
        }
    }
}