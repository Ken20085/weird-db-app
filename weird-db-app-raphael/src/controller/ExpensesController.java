package controller;

import dao.ExpenseDAO;
import dao.TripDAO;
import model.Expense;
import model.ExpenseRef;
import model.Trip;
import view.CliView;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ExpensesController {
    private final ExpenseDAO expenseDAO;
    private final TripDAO tripDAO;
    private final CliView view;

    public ExpensesController(ExpenseDAO expenseDAO, TripDAO tripDAO, CliView view) {
        this.expenseDAO = expenseDAO;
        this.tripDAO = tripDAO;
        this.view = view;
    }

    public void handleExpensesMenu() {
        while (true) {
            try {
                System.out.println("\n--- Expenses Menu ---");
                System.out.println("1. View Expense Types (expense_ref)");
                System.out.println("2. View Expenses by Trip");
                System.out.println("3. Add Expense");
                System.out.println("4. Update Expense");
                System.out.println("5. Delete Expense");
                System.out.println("6. Manage Expense Types (Add / Update / Delete)");
                System.out.println("0. Back to Main Menu");

                int choice = view.readInt("Choose an option: ");
                switch (choice) {
                    case 1 -> handleViewExpenseTypes();
                    case 2 -> handleViewExpensesByTrip();
                    case 3 -> handleAddExpense();
                    case 4 -> handleUpdateExpense();
                    case 5 -> handleDeleteExpense();
                    case 6 -> handleExpenseRefMenu();
                    case 0 -> { return; }
                    default -> view.showError("Invalid option. Please try again.");
                }
            } catch (SQLException e) {
                view.showError("Database error: " + e.getMessage());
            }
        }
    }

    private void handleExpenseRefMenu() throws SQLException {
        while (true) {
            System.out.println("\n--- Expense Types (expense_ref) Menu ---");
            System.out.println("1. View All Expense Types");
            System.out.println("2. Add Expense Type");
            System.out.println("3. Update Expense Type");
            System.out.println("4. Delete Expense Type");
            System.out.println("0. Back to Expenses Menu");

            int choice = view.readInt("Choose an option: ");
            switch (choice) {
                case 1 -> handleViewExpenseTypes();
                case 2 -> handleAddExpenseType();
                case 3 -> handleUpdateExpenseType();
                case 4 -> handleDeleteExpenseType();
                case 0 -> { return; }
                default -> view.showError("Invalid option. Please try again.");
            }
        }
    }

    private void handleViewExpenseTypes() throws SQLException {
        List<ExpenseRef> refs = expenseDAO.findAllExpenseRefs();
        view.printExpenseRefs(refs);
    }

    private void handleAddExpenseType() throws SQLException {
        System.out.println("\n--- Add Expense Type ---");
        String name = readNonBlank("Expense name: ");
        String category = readNonBlank("Category (e.g., Transportation, Lodging, Food): ");
        BigDecimal defaultCost = readNonNegativeBigDecimal("Default cost: ");
        String description = view.readLine("Description: ");

        ExpenseRef ref = new ExpenseRef();
        ref.setExpenseName(name);
        ref.setCategory(category);
        ref.setDefaultCost(defaultCost);
        ref.setDescription(description);

        int generatedId = expenseDAO.insertExpenseRef(ref);
        view.showMessage("Expense Type #" + generatedId + " (" + ref.getExpenseName() + ") added.");
    }

    private void handleUpdateExpenseType() throws SQLException {
        view.printExpenseRefs(expenseDAO.findAllExpenseRefs());
        int typeId = view.readInt("Enter Expense Type ID to update (0 to cancel): ");
        if (typeId == 0) return;

        ExpenseRef existing = expenseDAO.findExpenseRefById(typeId);
        if (existing == null) {
            view.showError("Expense Type #" + typeId + " not found.");
            return;
        }

        view.printExpenseRefs(List.of(existing));
        String name = readNonBlank("New expense name: ");
        String category = readNonBlank("New category: ");
        BigDecimal defaultCost = readNonNegativeBigDecimal("New default cost: ");
        String description = view.readLine("New description: ");

        existing.setExpenseName(name);
        existing.setCategory(category);
        existing.setDefaultCost(defaultCost);
        existing.setDescription(description);

        if (expenseDAO.updateExpenseRef(existing)) {
            view.showMessage("Expense Type #" + typeId + " updated successfully.");
        } else {
            view.showError("Failed to update Expense Type #" + typeId + ".");
        }
    }

    private void handleDeleteExpenseType() throws SQLException {
        view.printExpenseRefs(expenseDAO.findAllExpenseRefs());
        int typeId = view.readInt("Enter Expense Type ID to delete (0 to cancel): ");
        if (typeId == 0) return;

        try {
            if (expenseDAO.deleteExpenseRef(typeId)) {
                view.showMessage("Expense Type #" + typeId + " deleted successfully.");
            } else {
                view.showError("No Expense Type found with ID #" + typeId + ".");
            }
        } catch (SQLException e) {
            view.showError("Cannot delete Expense Type #" + typeId + " (it may still be referenced by existing expenses): " + e.getMessage());
        }
    }

    private void handleViewExpensesByTrip() throws SQLException {
        Integer tripId = promptValidTripId();
        if (tripId == null) return;

        List<Expense> expenses = expenseDAO.findByTripId(tripId);
        view.printExpenses(expenses);
    }

    private void handleAddExpense() throws SQLException {
        Integer tripId = promptValidTripId();
        if (tripId == null) return;

        Integer expenseTypeId = promptValidExpenseTypeId();
        if (expenseTypeId == null) return;

        BigDecimal amount = readNonNegativeBigDecimal("Enter base amount: ");
        BigDecimal tax = readNonNegativeBigDecimal("Enter tax amount: ");
        LocalDate deadline = view.readLocalDate("Enter payment deadline");

        Expense expense = new Expense();
        expense.setTripId(tripId);
        expense.setExpenseTypeId(expenseTypeId);
        expense.setAmount(amount);
        expense.setTax(tax);
        expense.setDeadline(deadline);

        int generatedId = expenseDAO.insert(expense);
        view.showMessage("Expense #" + generatedId + " added (Total: " + expense.getTotal() + ").");
    }

    private void handleUpdateExpense() throws SQLException {
        int expenseId = view.readInt("Enter Expense ID to update (0 to cancel): ");
        if (expenseId == 0) return;

        Expense existing = expenseDAO.findById(expenseId);
        if (existing == null) {
            view.showError("Expense #" + expenseId + " not found.");
            return;
        }

        view.printExpenses(List.of(existing));

        Integer tripId = promptValidTripId();
        if (tripId == null) return;

        Integer expenseTypeId = promptValidExpenseTypeId();
        if (expenseTypeId == null) return;

        BigDecimal amount = readNonNegativeBigDecimal("Enter new base amount: ");
        BigDecimal tax = readNonNegativeBigDecimal("Enter new tax amount: ");
        LocalDate deadline = view.readLocalDate("Enter new payment deadline");

        existing.setTripId(tripId);
        existing.setExpenseTypeId(expenseTypeId);
        existing.setAmount(amount);
        existing.setTax(tax);
        existing.setDeadline(deadline);

        if (expenseDAO.update(existing)) {
            view.showMessage("Expense #" + expenseId + " updated successfully.");
        } else {
            view.showError("Failed to update Expense #" + expenseId + ".");
        }
    }

    private void handleDeleteExpense() throws SQLException {
        int expenseId = view.readInt("Enter Expense ID to delete (0 to cancel): ");
        if (expenseId == 0) return;

        if (expenseDAO.delete(expenseId)) {
            view.showMessage("Expense #" + expenseId + " deleted successfully.");
        } else {
            view.showError("No expense found with ID #" + expenseId + ".");
        }
    }

    private Integer promptValidTripId() throws SQLException {
        List<Trip> trips = tripDAO.findAll();
        if (trips.isEmpty()) {
            view.showMessage("No trips found. Create a trip first.");
            return null;
        }
        view.printTrips(trips);

        while (true) {
            int tripId = view.readInt("Enter Trip ID (0 to cancel): ");
            if (tripId == 0) return null;

            for (Trip trip : trips) {
                if (trip.getTripId() == tripId) {
                    return tripId;
                }
            }
            view.showError("Trip #" + tripId + " not found. Try again.");
        }
    }

    private Integer promptValidExpenseTypeId() throws SQLException {
        List<ExpenseRef> refs = expenseDAO.findAllExpenseRefs();
        if (refs.isEmpty()) {
            view.showError("No expense types found in expense_ref. Add one via option 6 first.");
            return null;
        }
        view.printExpenseRefs(refs);

        while (true) {
            int expenseTypeId = view.readInt("Enter Expense Type ID (0 to cancel): ");
            if (expenseTypeId == 0) return null;

            for (ExpenseRef ref : refs) {
                if (ref.getExpenseTypeId() == expenseTypeId) {
                    return expenseTypeId;
                }
            }
            view.showError("Expense Type #" + expenseTypeId + " not found. Choose one from the list above.");
        }
    }

    private BigDecimal readNonNegativeBigDecimal(String prompt) {
        while (true) {
            BigDecimal value = view.readBigDecimal(prompt);
            if (value.compareTo(BigDecimal.ZERO) >= 0) {
                return value;
            }
            view.showError("Amount cannot be negative.");
        }
    }

    private String readNonBlank(String prompt) {
        while (true) {
            String input = view.readLine(prompt);
            if (!input.isBlank()) {
                return input;
            }
            view.showError("This field cannot be blank.");
        }
    }
}