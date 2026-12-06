public class Truck extends Vehicle {
    Truck(String plate) { super(plate); }

    public String getType() { return "TRUCK"; }

    public double getRatePerHour() { return 60; }

    @Override
    public double calculateFee(long minutes) {
        return super.calculateFee(minutes) + 50;
    }
}
