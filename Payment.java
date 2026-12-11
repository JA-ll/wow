import java.sql.Timestamp;

public class Payment extends BaseEntity {
    private int sessionId;
    private String unitName, customerName, method;
    private double amountDue, amountPaid;
    private Timestamp paidAt;

    public Payment(int sessionId, double amountPaid, String method) {
        this.sessionId = sessionId;
        this.amountPaid = amountPaid;
        this.method = method;
    }

    public Payment(int id, int sessionId, String unitName, String customerName,
                   double amountDue, double amountPaid, String method, Timestamp paidAt) {
        setId(id);
        this.sessionId = sessionId;
        this.unitName = unitName;
        this.customerName = customerName;
        this.amountDue = amountDue;
        this.amountPaid = amountPaid;
        this.method = method;
        this.paidAt = paidAt;
    }
    public int getSessionId() { return sessionId; }
    public String getUnitName() { return unitName; }
    public String getCustomerName() { return customerName; }
    public double getAmountDue() { return amountDue; }
    public double getAmountPaid() { return amountPaid; }
    public String getMethod() { return method; }
    public Timestamp getPaidAt() { return paidAt; }

    @Override
    public String getDisplayName() { return "Payment #" + getId() + " - PHP " + amountPaid; }
}