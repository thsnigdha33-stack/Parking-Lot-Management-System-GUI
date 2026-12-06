import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final Path USERS   = Paths.get("users.txt");
    private static final Path TICKETS = Paths.get("tickets.txt");

    static List<User> loadUsers() {
        List<User> list = new ArrayList<>();
        for (String line : readLines(USERS)) {
            User u = User.fromFileString(line);
            if (u != null) list.add(u);
        }
        return list;
    }

    static void saveUsers(List<User> users) {
        List<String> lines = new ArrayList<>();
        for (User u : users) lines.add(u.toFileString());
        writeLines(USERS, lines);
    }

    static List<Ticket> loadTickets() {
        List<Ticket> list = new ArrayList<>();
        for (String line : readLines(TICKETS)) {
            try {
                Ticket t = Ticket.fromFileString(line);
                if (t != null) list.add(t);
            } catch (NumberFormatException ignored) { }
        }
        return list;
    }

    static void saveTickets(List<Ticket> tickets) {
        List<String> lines = new ArrayList<>();
        for (Ticket t : tickets) lines.add(t.toFileString());
        writeLines(TICKETS, lines);
    }

    private static List<String> readLines(Path p) {
        try {
            if (!Files.exists(p)) return new ArrayList<>();
            return Files.readAllLines(p, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("File read error: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private static void writeLines(Path p, List<String> lines) {
        try {
            Files.write(p, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("File write error: " + e.getMessage());
        }
    }
}
