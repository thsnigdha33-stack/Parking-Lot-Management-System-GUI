import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");
    private static List<User> users = FileManager.loadUsers();
    private static final ParkingLot lot = new ParkingLot(20);
    private static final String[] SECURITY_QUESTIONS = {
        "What is your pet's name?",
        "What is your favorite color?",
        "What city were you born in?",
        "What is your mother's maiden name?",
        "What is your favorite food?"
    };

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=========================================");
            System.out.println("   PARKING LOT MANAGEMENT SYSTEM");
            System.out.println("=========================================");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Forgot Password");
            System.out.println("4. Exit");
            System.out.print("Choose: ");
            switch (sc.nextLine().trim()) {
                case "1": { User u = login(); if (u != null) dashboard(u); break; }
                case "2": register(); break;
                case "3": forgotPassword(); break;
                case "4": System.out.println("Goodbye! All data is saved."); return;
                default:  System.out.println("Invalid choice.");
            }
        }
    }

    private static void register() {
        System.out.println("\n--- REGISTRATION ---");
        String name;
        while (true) {
            System.out.print("Full name: ");
            name = sc.nextLine().trim();
            if (Validator.isValidName(name)) break;
            System.out.println("Invalid name (letters/spaces only, 2-30 chars).");
        }

        String id;
        while (true) {
            System.out.print("Email / Phone (01XXXXXXXXX) / Username: ");
            id = sc.nextLine().trim();
            if (!Validator.isValidIdentifier(id)) {
                System.out.println("Invalid! Use a valid email, BD phone number, or username (4-16 chars, starts with a letter).");
                continue;
            }
            if (findUser(id) != null) {
                System.out.println("This account already exists. Try another.");
                continue;
            }
            break;
        }

        String pass;
        while (true) {
            System.out.print("Password (Upper, Lower, Number, Symbol, min 8): ");
            pass = sc.nextLine();
            String err = Validator.checkPassword(pass);
            if (err != null) { System.out.println(err); continue; }
            System.out.print("Confirm password: ");
            if (!pass.equals(sc.nextLine())) { System.out.println("Passwords do not match."); continue; }
            break;
        }

        System.out.println("\nChoose a security question:");
        for (int i = 0; i < SECURITY_QUESTIONS.length; i++) {
            System.out.println((i + 1) + ". " + SECURITY_QUESTIONS[i]);
        }
        int qIndex;
        while (true) {
            System.out.print("Choose (1-" + SECURITY_QUESTIONS.length + "): ");
            try {
                qIndex = Integer.parseInt(sc.nextLine().trim()) - 1;
                if (qIndex >= 0 && qIndex < SECURITY_QUESTIONS.length) break;
            } catch (NumberFormatException ignored) {}
            System.out.println("Invalid choice.");
        }

        System.out.print("Your answer: ");
        String answer = sc.nextLine().trim().toLowerCase();
        if (answer.isEmpty()) {
            System.out.println("Answer cannot be empty. Registration cancelled.");
            return;
        }

        users.add(new User(name, Validator.normalize(id), Security.hash(pass), SECURITY_QUESTIONS[qIndex], Security.hash(answer)));
        FileManager.saveUsers(users);
        System.out.println("Registration successful! You can login now.");
    }

    private static User login() {
        System.out.println("\n--- LOGIN ---");
        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.print("Email / Phone / Username: ");
            String id = sc.nextLine().trim();
            System.out.print("Password: ");
            String pass = sc.nextLine();
            User u = findUser(id);
            if (u != null && u.checkPassword(pass)) {
                System.out.println("Welcome, " + u.getName() + "!");
                return u;
            }
            System.out.println("Wrong credentials. Attempts left: " + (3 - attempt));
        }
        System.out.println("Too many failed attempts.");
        return null;
    }

    private static void forgotPassword() {
        System.out.println("\n--- FORGOT PASSWORD ---");
        System.out.print("Enter your Email / Phone / Username: ");
        String id = sc.nextLine().trim();
        User u = findUser(id);
        if (u == null) {
            System.out.println("No account found with this identifier.");
            return;
        }

        System.out.println("Security Question: " + u.getSecurityQuestion());
        System.out.print("Your answer: ");
        String answer = sc.nextLine().trim();

        if (!u.checkSecurityAnswer(answer)) {
            System.out.println("Wrong answer. Password reset failed.");
            return;
        }

        String newPass;
        while (true) {
            System.out.print("New Password (Upper, Lower, Number, Symbol, min 8): ");
            newPass = sc.nextLine();
            String err = Validator.checkPassword(newPass);
            if (err != null) { System.out.println(err); continue; }
            System.out.print("Confirm new password: ");
            if (!newPass.equals(sc.nextLine())) { System.out.println("Passwords do not match."); continue; }
            break;
        }

        u.setPassword(newPass);
        FileManager.saveUsers(users);
        System.out.println("Password reset successful! You can login now.");
    }

    private static User findUser(String id) {
        String key = Validator.normalize(id);
        for (User u : users) if (u.getIdentifier().equalsIgnoreCase(key)) return u;
        return null;
    }

    private static void dashboard(User user) {
        while (true) {
            System.out.println("\n--- DASHBOARD (" + user.getName() + ") ---");
            System.out.println("Free slots: " + lot.freeCount() + "/" + lot.getCapacity());
            System.out.println("1. Park a vehicle");
            System.out.println("2. Exit vehicle & pay");
            System.out.println("3. View currently parked vehicles");
            System.out.println("4. My parking history");
            System.out.println("5. Rate chart");
            System.out.println("6. Logout");
            System.out.print("Choose: ");
            switch (sc.nextLine().trim()) {
                case "1": parkVehicle(user); break;
                case "2": exitVehicle(); break;
                case "3": showParked(); break;
                case "4": showHistory(user); break;
                case "5": showRates(); break;
                case "6": System.out.println("Logged out."); return;
                default:  System.out.println("Invalid choice.");
            }
        }
    }

    private static void parkVehicle(User user) {
        if (lot.freeCount() == 0) { System.out.println("Parking lot is FULL!"); return; }
        System.out.println("Vehicle type: 1. Bike  2. Car  3. Truck");
        System.out.print("Choose: ");
        String type;
        switch (sc.nextLine().trim()) {
            case "1": type = "BIKE";  break;
            case "2": type = "CAR";   break;
            case "3": type = "TRUCK"; break;
            default: System.out.println("Invalid type."); return;
        }
        System.out.print("Plate number: ");
        String plate = sc.nextLine().trim().toUpperCase();
        if (!Validator.isValidPlate(plate)) { System.out.println("Invalid plate number."); return; }
        if (lot.findActiveByPlate(plate) != null) { System.out.println("This vehicle is already parked."); return; }

        Ticket t = lot.park(VehicleFactory.create(type, plate), user.getIdentifier());
        System.out.println("\n****** PARKING TICKET ******");
        System.out.println("Ticket ID : " + t.getId());
        System.out.println("Vehicle   : " + type + " (" + plate + ")");
        System.out.println("Slot No   : " + t.getSlot());
        System.out.println("Entry     : " + format(t.getEntryMillis()));
        System.out.println("****************************");
    }

    private static void exitVehicle() {
        System.out.print("Plate number: ");
        String plate = sc.nextLine().trim().toUpperCase();
        Ticket t = lot.exit(plate);
        if (t == null) { System.out.println("No parked vehicle found with this plate."); return; }
        long mins = Math.max(1, (t.getExitMillis() - t.getEntryMillis()) / 60000);
        System.out.println("\n========== RECEIPT ==========");
        System.out.println("Ticket ID : " + t.getId());
        System.out.println("Vehicle   : " + t.getVehicle().getType() + " (" + plate + ")");
        System.out.println("Slot No   : " + t.getSlot());
        System.out.println("Entry     : " + format(t.getEntryMillis()));
        System.out.println("Exit      : " + format(t.getExitMillis()));
        System.out.println("Duration  : " + mins + " min");
        System.out.println("TOTAL FEE : " + t.getFee() + " BDT");
        System.out.println("=============================");
    }

    private static void showParked() {
        List<Ticket> list = lot.activeTickets();
        if (list.isEmpty()) { System.out.println("No vehicles parked."); return; }
        System.out.printf("%-6s %-12s %-7s %-5s %s%n", "ID", "Plate", "Type", "Slot", "Entry");
        for (Ticket t : list)
            System.out.printf("%-6s %-12s %-7s %-5d %s%n", t.getId(), t.getVehicle().getPlate(),
                    t.getVehicle().getType(), t.getSlot(), format(t.getEntryMillis()));
    }

    private static void showHistory(User user) {
        List<Ticket> list = lot.historyOf(user.getIdentifier());
        if (list.isEmpty()) { System.out.println("No history yet."); return; }
        double total = 0;
        System.out.printf("%-6s %-12s %-7s %-10s%n", "ID", "Plate", "Type", "Fee(BDT)");
        for (Ticket t : list) {
            System.out.printf("%-6s %-12s %-7s %-10.1f%n", t.getId(), t.getVehicle().getPlate(),
                    t.getVehicle().getType(), t.getFee());
            total += t.getFee();
        }
        System.out.println("Total paid: " + total + " BDT");
    }

    private static void showRates() {
        System.out.println("Bike  : 10 BDT/hour");
        System.out.println("Car   : 30 BDT/hour");
        System.out.println("Truck : 60 BDT/hour + 50 BDT surcharge");
        System.out.println("(Minimum charge = 1 hour, partial hour counted as full hour)");
    }

    private static String format(long millis) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault()).format(FMT);
    }
}
