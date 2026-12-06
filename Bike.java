public class Bike extends Vehicle {
    Bike(String plate) { super(plate); }

    public String getType() { return "BIKE"; }

    public double getRatePerHour() { return 10; }
}
