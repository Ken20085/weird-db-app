package model;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Expense {
    private int expenseId;
    private int tripId;
    private int expenseTypeId;
    private String expenseName;
    private LocalDate deadline;
    private BigDecimal amount;
    private BigDecimal tax;

    public Expense() {}

    public Expense(int expenseId, int tripId, int expenseTypeId, String expenseName,
                   LocalDate deadline, BigDecimal amount, BigDecimal tax) {
        this.expenseId = expenseId;
        this.tripId = tripId;
        this.expenseTypeId = expenseTypeId;
        this.expenseName = expenseName;
        this.deadline = deadline;
        this.amount = amount;
        this.tax = tax;
    }

    public BigDecimal getTotal() {
        BigDecimal base = amount != null ? amount : BigDecimal.ZERO;
        BigDecimal taxVal = tax != null ? tax : BigDecimal.ZERO;
        return base.add(taxVal);
    }

    public int getExpenseId() { return expenseId; }
    public void setExpenseId(int expenseId) { this.expenseId = expenseId; }
    public int getTripId() { return tripId; }
    public void setTripId(int tripId) { this.tripId = tripId; }
    public int getExpenseTypeId() { return expenseTypeId; }
    public void setExpenseTypeId(int expenseTypeId) { this.expenseTypeId = expenseTypeId; }
    public String getExpenseName() { return expenseName; }
    public void setExpenseName(String expenseName) { this.expenseName = expenseName; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getTax() { return tax; }
    public void setTax(BigDecimal tax) { this.tax = tax; }
}
