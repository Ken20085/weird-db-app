package dao;

import model.*;
import config.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDAO {
    public int insert(Expense expense) throws SQLException {
        String sql = """
                INSERT INTO expense
                    (trip_id, expense_type_id, deadline, amount, tax)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, expense.getTripId());
            stmt.setInt(2, expense.getExpenseTypeId());
            stmt.setDate(3, expense.getDeadline() != null ? Date.valueOf(expense.getDeadline()) : null);
            stmt.setBigDecimal(4, expense.getAmount());
            stmt.setBigDecimal(5, expense.getTax());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserting expense failed, no rows affected.");
            }

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    expense.setExpenseId(generatedId);
                    return generatedId;
                }
            }
            throw new SQLException("Inserting expense failed, no ID obtained.");
        }
    }

    public Expense findById(int expenseId) throws SQLException {
        String sql = """
                SELECT e.expense_id, e.trip_id, e.expense_type_id, r.expense_name,
                       e.deadline, e.amount, e.tax
                FROM expense e
                LEFT JOIN expense_ref r ON e.expense_type_id = r.expense_type_id
                WHERE e.expense_id = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, expenseId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapExpenseRow(rs);
                }
            }
        }
        return null;
    }

    public List<Expense> findByTripId(int tripId) throws SQLException {
        String sql = """
                SELECT e.expense_id, e.trip_id, e.expense_type_id, r.expense_name,
                       e.deadline, e.amount, e.tax
                FROM expense e
                LEFT JOIN expense_ref r ON e.expense_type_id = r.expense_type_id
                WHERE e.trip_id = ?
                ORDER BY e.deadline ASC, e.expense_id ASC
                """;

        List<Expense> expenses = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, tripId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapExpenseRow(rs));
                }
            }
        }
        return expenses;
    }

    public boolean update(Expense expense) throws SQLException {
        String sql = """
                UPDATE expense
                SET trip_id = ?, expense_type_id = ?, deadline = ?, amount = ?, tax = ?
                WHERE expense_id = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, expense.getTripId());
            stmt.setInt(2, expense.getExpenseTypeId());
            stmt.setDate(3, expense.getDeadline() != null ? Date.valueOf(expense.getDeadline()) : null);
            stmt.setBigDecimal(4, expense.getAmount());
            stmt.setBigDecimal(5, expense.getTax());
            stmt.setInt(6, expense.getExpenseId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean delete(int expenseId) throws SQLException {
        String sql = "DELETE FROM expense WHERE expense_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, expenseId);
            return stmt.executeUpdate() > 0;
        }
    }

    public List<ExpenseRef> findAllExpenseRefs() throws SQLException {
        String sql = """
                SELECT expense_type_id, expense_name, category, default_cost, description
                FROM expense_ref
                ORDER BY category ASC, expense_name ASC
                """;

        List<ExpenseRef> refs = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                ExpenseRef ref = new ExpenseRef();
                ref.setExpenseTypeId(rs.getInt("expense_type_id"));
                ref.setExpenseName(rs.getString("expense_name"));
                ref.setCategory(rs.getString("category"));
                ref.setDefaultCost(rs.getBigDecimal("default_cost"));
                ref.setDescription(rs.getString("description"));
                refs.add(ref);
            }
        }
        return refs;
    }

    public ExpenseRef findExpenseRefById(int expenseTypeId) throws SQLException {
        String sql = """
                SELECT expense_type_id, expense_name, category, default_cost, description
                FROM expense_ref
                WHERE expense_type_id = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, expenseTypeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapExpenseRefRow(rs);
                }
            }
        }
        return null;
    }

    private Expense mapExpenseRow(ResultSet rs) throws SQLException {
        Date deadlineDate = rs.getDate("deadline");

        Expense expense = new Expense();
        expense.setExpenseId(rs.getInt("expense_id"));
        expense.setTripId(rs.getInt("trip_id"));
        expense.setExpenseTypeId(rs.getInt("expense_type_id"));
        expense.setExpenseName(rs.getString("expense_name"));
        expense.setDeadline(deadlineDate != null ? deadlineDate.toLocalDate() : null);
        expense.setAmount(rs.getBigDecimal("amount"));
        expense.setTax(rs.getBigDecimal("tax"));
        return expense;
    }

    private ExpenseRef mapExpenseRefRow(ResultSet rs) throws SQLException {
        ExpenseRef ref = new ExpenseRef();
        ref.setExpenseTypeId(rs.getInt("expense_type_id"));
        ref.setExpenseName(rs.getString("expense_name"));
        ref.setCategory(rs.getString("category"));
        ref.setDefaultCost(rs.getBigDecimal("default_cost"));
        ref.setDescription(rs.getString("description"));
        return ref;
    }

    public int insertExpenseRef(ExpenseRef ref) throws SQLException {
        String sql = """
                INSERT INTO expense_ref
                    (expense_name, category, default_cost, description)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, ref.getExpenseName());
            stmt.setString(2, ref.getCategory());
            stmt.setBigDecimal(3, ref.getDefaultCost());
            stmt.setString(4, ref.getDescription());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Inserting expense type failed, no rows affected.");
            }

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    ref.setExpenseTypeId(generatedId);
                    return generatedId;
                }
            }
            throw new SQLException("Inserting expense type failed, no ID obtained.");
        }
    }

    public boolean updateExpenseRef(ExpenseRef ref) throws SQLException {
        String sql = """
                UPDATE expense_ref
                SET expense_name = ?, category = ?, default_cost = ?, description = ?
                WHERE expense_type_id = ?
                """;

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, ref.getExpenseName());
            stmt.setString(2, ref.getCategory());
            stmt.setBigDecimal(3, ref.getDefaultCost());
            stmt.setString(4, ref.getDescription());
            stmt.setInt(5, ref.getExpenseTypeId());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteExpenseRef(int expenseTypeId) throws SQLException {
        String sql = "DELETE FROM expense_ref WHERE expense_type_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, expenseTypeId);
            return stmt.executeUpdate() > 0;
        }
    }
}
