package controller;

import dao.*;
import model.*;
import view.*;
import config.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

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

    // region Sales Repor

    public void generateSalesReport() {
        try {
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
                        if (expense.getTotal() != null) {
                            expenseRevenue = expenseRevenue.add(expense.getTotal());
                        }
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
        } catch (SQLException e) {
            view.showMessage("Error generating sales report: " + e.getMessage());
        }
    }

    // endregion

    // region Popular Destinations

    public void generatePopularDestinationsReport() {
        try {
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
        catch (SQLException e) {
            view.showMessage("Error generating sales report: " + e.getMessage());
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

    // endregion

    // region Peak period report

    public void showPeakPeriodReport() {
        String sql = """
                SELECT
                    DATE_FORMAT(t.start_date, '%Y-%m') AS period_month,
                    COUNT(DISTINCT t.trip_id) AS total_trips,
                    COUNT(DISTINCT tht.traveler_traveler_id) AS unique_users,
                    SUM(t.num_of_pax) AS total_pax
                FROM trip t
                LEFT JOIN trip_has_traveler tht ON tht.trip_trip_id = t.trip_id
                GROUP BY period_month
                ORDER BY total_pax DESC, unique_users DESC, period_month ASC
                """;

        System.out.println("\n==================== PEAK PERIOD REPORT ====================");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            boolean hasData = false;
            int rank = 1;
            String peakMonth = null;
            int peakPax = 0;

            System.out.printf("%-6s %-12s %-12s %-14s %-12s%n",
                    "RANK", "MONTH", "TRIPS", "UNIQUE USERS", "TOTAL PAX");
            System.out.println("------------------------------------------------------------");

            while (rs.next()) {
                hasData = true;
                String rawMonth = rs.getString("period_month");
                String month = rawMonth != null ? rawMonth : "Unscheduled";
                int trips = rs.getInt("total_trips");
                int uniqueUsers = rs.getInt("unique_users");
                int totalPax = rs.getInt("total_pax");

                if (rank == 1) {
                    peakMonth = month;
                    peakPax = totalPax;
                }

                System.out.printf("%-6d %-12s %-12d %-14d %-12d%n",
                        rank++, month, trips, uniqueUsers, totalPax);
            }

            if (!hasData) {
                System.out.println("No trip data available.");
            } else {
                System.out.println("------------------------------------------------------------");
                System.out.printf("PEAK PERIOD: %s (%d total pax)%n", peakMonth, peakPax);
                System.out.println("============================================================");
            }
        } catch (SQLException e) {
            view.showMessage("Error loading peak period report: " + e.getMessage());
        }
    }

    // endregion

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
