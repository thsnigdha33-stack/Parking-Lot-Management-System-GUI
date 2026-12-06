public class Car extends Vehicle {
    Car(String plate) { super(plate); }

    public String getType() { return "CAR"; }

    public double getRatePerHour() { return 30; }
}
