public class Computer extends BaseEntity {
    private String unitName, specs, status;
    private double hourlyRate;

    public Computer(String unitName, String specs, double hourlyRate, String status) {
        this.unitName = unitName;
        this.specs = specs;
        this.hourlyRate = hourlyRate;
        this.status = status;
    }
    public String getUnitName() { return unitName; }
    public String getSpecs() { return specs; }
    public double getHourlyRate() { return hourlyRate; }
    public String getStatus() { return status; }

    @Override
    public String getDisplayName() { return unitName + " - PHP " + hourlyRate + "/hr"; }
}