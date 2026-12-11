public class Customer extends BaseEntity {
    private String customerCode, fullName, contactNo;

    public Customer(String customerCode, String fullName, String contactNo) {
        this.customerCode = customerCode;
        this.fullName = fullName;
        this.contactNo = contactNo;
    }
    public String getCustomerCode() { return customerCode; }
    public String getFullName() { return fullName; }
    public String getContactNo() { return contactNo; }

    @Override
    public String getDisplayName() { return customerCode + " - " + fullName; }
}