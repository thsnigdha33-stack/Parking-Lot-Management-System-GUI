import java.util.ArrayList;
import java.util.List;

public class ParkingLot {
    private final int capacity;
    private final List<Ticket> tickets;

    ParkingLot(int capacity) {
        this.capacity = capacity;
        this.tickets = FileManager.loadTickets();
    }

    public int getCapacity() { return capacity; }

    List<Ticket> activeTickets() {
        List<Ticket> r = new ArrayList<>();
        for (Ticket t : tickets) if (t.isActive()) r.add(t);
        return r;
    }

    List<Ticket> historyOf(String user) {
        List<Ticket> r = new ArrayList<>();
        for (Ticket t : tickets) if (!t.isActive() && t.getParkedBy().equals(user)) r.add(t);
        return r;
    }

    Ticket findActiveByPlate(String plate) {
        for (Ticket t : tickets)
            if (t.isActive() && t.getVehicle().getPlate().equalsIgnoreCase(plate)) return t;
        return null;
    }

    int firstFreeSlot() {
        boolean[] used = new boolean[capacity + 1];
        for (Ticket t : activeTickets())
            if (t.getSlot() >= 1 && t.getSlot() <= capacity) used[t.getSlot()] = true;
        for (int i = 1; i <= capacity; i++) if (!used[i]) return i;
        return -1;
    }

    int freeCount() { return capacity - activeTickets().size(); }

    Ticket park(Vehicle v, String user) {
        int slot = firstFreeSlot();
        if (slot == -1) return null;
        int next = 1;
        for (Ticket t : tickets) {
            int n = Integer.parseInt(t.getId().substring(1));
            if (n >= next) next = n + 1;
        }
        Ticket t = new Ticket("T" + next, v, slot, System.currentTimeMillis(), 0, 0, user);
        tickets.add(t);
        FileManager.saveTickets(tickets);
        return t;
    }

    Ticket exit(String plate) {
        Ticket t = findActiveByPlate(plate);
        if (t == null) return null;
        t.close(System.currentTimeMillis());
        FileManager.saveTickets(tickets);
        return t;
    }
}
