package model;
import java.math.BigDecimal;

public class ExpenseRef {
    private int expenseTypeId;
    private String expenseName;
    private String category;
    private BigDecimal defaultCost;
    private String description;

    public ExpenseRef() {}

    public ExpenseRef(int expenseTypeId, String expenseName, String category,
                      BigDecimal defaultCost, String description) {
        this.expenseTypeId = expenseTypeId;
        this.expenseName = expenseName;
        this.category = category;
        this.defaultCost = defaultCost;
        this.description = description;
    }

    public int getExpenseTypeId() { return expenseTypeId; }
    public void setExpenseTypeId(int expenseTypeId) { this.expenseTypeId = expenseTypeId; }
    public String getExpenseName() { return expenseName; }
    public void setExpenseName(String expenseName) { this.expenseName = expenseName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getDefaultCost() { return defaultCost; }
    public void setDefaultCost(BigDecimal defaultCost) { this.defaultCost = defaultCost; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
