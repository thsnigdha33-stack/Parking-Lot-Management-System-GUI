public class VehicleFactory {
    static Vehicle create(String type, String plate) {
        switch (type) {
            case "BIKE":  return new Bike(plate);
            case "CAR":   return new Car(plate);
            case "TRUCK": return new Truck(plate);
            default:      return null;
        }
    }
}
