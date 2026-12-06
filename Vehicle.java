public abstract class Vehicle implements Billable {
    private final String plate;

    Vehicle(String plate) { this.plate = plate; }

    public String getPlate() { return plate; }

    public abstract String getType();
    public abstract double getRatePerHour();

    @Override
    public double calculateFee(long minutes) {
        long hours = Math.max(1, (long) Math.ceil(minutes / 60.0));
        return hours * getRatePerHour();
    }
}
