import java.sql.Timestamp;

public class Session extends BaseEntity {
    private int computerId, customerId, minutes;
    private String unitName, customerName, status;
    private Timestamp startTime, endTime;
    private double amount;

    // Used when starting a new session
    public Session(int computerId, int customerId) {
        this.computerId = computerId;
        this.customerId = customerId;
    }

    // Used when reading from the database
    public Session(int id, int computerId, int customerId, String unitName, String customerName,
                   Timestamp startTime, Timestamp endTime, int minutes, double amount, String status) {
        setId(id);
        this.computerId = computerId;
        this.customerId = customerId;
        this.unitName = unitName;
        this.customerName = customerName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.minutes = minutes;
        this.amount = amount;
        this.status = status;
    }
    public int getComputerId() { return computerId; }
    public int getCustomerId() { return customerId; }
    public String getUnitName() { return unitName; }
    public String getCustomerName() { return customerName; }
    public Timestamp getStartTime() { return startTime; }
    public Timestamp getEndTime() { return endTime; }
    public int getMinutes() { return minutes; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }

    @Override
    public String getDisplayName() {
        return "Session #" + getId() + " | " + unitName + " | " + customerName + " | PHP " + amount;
    }
}