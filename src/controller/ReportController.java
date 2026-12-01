package controller;

import config.DatabaseConfig;
import view.CliView;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportController {
    private final CliView view;

    public ReportController(CliView view) {
        this.view = view;
    }

    public void showMonthlySalesReport() throws SQLException {
        String sql = """
                SELECT
                    DATE_FORMAT(t.end_date, '%Y-%m') AS report_month,
                    t.trip_id,
                    t.title,
                    t.destination,
                    t.end_date,
                    COALESCE(e.expense_total, 0.00) AS recorded_expenses,
                    COALESCE(i.itinerary_total, 0.00) AS itinerary_costs,
                    (COALESCE(e.expense_total, 0.00) + COALESCE(i.itinerary_total, 0.00)) AS trip_total
                FROM trip t
                LEFT JOIN (
                    SELECT trip_id, SUM(amount + COALESCE(tax, 0)) AS expense_total
                    FROM expense
                    GROUP BY trip_id
                ) e ON t.trip_id = e.trip_id
                LEFT JOIN (
                    SELECT trip_id, SUM(COALESCE(cost, 0)) AS itinerary_total
                    FROM itinerary
                    GROUP BY trip_id
                ) i ON t.trip_id = i.trip_id
                ORDER BY report_month DESC, t.end_date ASC, t.trip_id ASC
                """;

        System.out.println("\n==================== MONTHLY SALES REPORT ====================");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            String currentMonth = null;
            BigDecimal monthExpenses = BigDecimal.ZERO;
            BigDecimal monthItinerary = BigDecimal.ZERO;
            BigDecimal monthTotal = BigDecimal.ZERO;
            BigDecimal grandTotal = BigDecimal.ZERO;
            int monthTripCount = 0;
            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                String month = rs.getString("report_month");

                if (currentMonth != null && !currentMonth.equals(month)) {
                    printMonthSubtotal(currentMonth, monthTripCount, monthExpenses, monthItinerary, monthTotal);
                    monthExpenses = BigDecimal.ZERO;
                    monthItinerary = BigDecimal.ZERO;
                    monthTotal = BigDecimal.ZERO;
                    monthTripCount = 0;
                }

                if (!month.equals(currentMonth)) {
                    currentMonth = month;
                    System.out.println("\n--- Month: " + currentMonth + " ---");
                    System.out.printf("%-6s %-20s %-14s %-12s %-12s %-12s %-12s%n",
                            "ID", "TRIP TITLE", "DESTINATION", "END DATE", "EXPENSES", "ITINERARY", "TOTAL");
                }

                int tripId = rs.getInt("trip_id");
                String title = rs.getString("title");
                String destination = rs.getString("destination");
                String endDate = rs.getDate("end_date").toString();
                BigDecimal expenses = rs.getBigDecimal("recorded_expenses");
                BigDecimal itinerary = rs.getBigDecimal("itinerary_costs");
                BigDecimal total = rs.getBigDecimal("trip_total");

                System.out.printf("%-6d %-20s %-14s %-12s %-12.2f %-12.2f %-12.2f%n",
                        tripId, title, destination, endDate, expenses, itinerary, total);

                monthExpenses = monthExpenses.add(expenses);
                monthItinerary = monthItinerary.add(itinerary);
                monthTotal = monthTotal.add(total);
                grandTotal = grandTotal.add(total);
                monthTripCount++;
            }

            if (!hasData) {
                System.out.println("\nNo finished trips found yet.");
            } else {
                printMonthSubtotal(currentMonth, monthTripCount, monthExpenses, monthItinerary, monthTotal);
                System.out.println("\n==============================================================");
                System.out.printf("ALL-TIME FINISHED TRIPS TOTAL: %.2f%n", grandTotal);
                System.out.println("==============================================================");
            }
        }
    }

    private void printMonthSubtotal(String month, int count, BigDecimal expenses,
                                    BigDecimal itinerary, BigDecimal total) {
        System.out.println("--------------------------------------------------------------------------------------------");
        System.out.printf("Subtotal for %s (%d trip%s) | Expenses: %.2f | Itinerary: %.2f | Month Total: %.2f%n",
                month, count, count == 1 ? "" : "s", expenses, itinerary, total);
    }
}