public class Ticket {
    private final String id;
    private final Vehicle vehicle;
    private final int slot;
    private final long entryMillis;
    private long exitMillis;
    private double fee;
    private final String parkedBy;

    Ticket(String id, Vehicle vehicle, int slot, long entryMillis, long exitMillis, double fee, String parkedBy) {
        this.id = id; this.vehicle = vehicle; this.slot = slot;
        this.entryMillis = entryMillis; this.exitMillis = exitMillis;
        this.fee = fee; this.parkedBy = parkedBy;
    }

    public String getId() { return id; }
    public Vehicle getVehicle() { return vehicle; }
    public int getSlot() { return slot; }
    public long getEntryMillis() { return entryMillis; }
    public long getExitMillis() { return exitMillis; }
    public double getFee() { return fee; }
    public String getParkedBy() { return parkedBy; }
    public boolean isActive() { return exitMillis == 0; }

    void close(long exitMillis) {
        this.exitMillis = exitMillis;
        long minutes = Math.max(1, (exitMillis - entryMillis) / 60000);
        this.fee = vehicle.calculateFee(minutes);
    }

    String toFileString() {
        return id + "|" + vehicle.getPlate() + "|" + vehicle.getType() + "|" + slot + "|"
                + entryMillis + "|" + exitMillis + "|" + fee + "|" + parkedBy;
    }

    static Ticket fromFileString(String line) {
        String[] p = line.split("\\|");
        if (p.length != 8) return null;
        Vehicle v = VehicleFactory.create(p[2], p[1]);
        if (v == null) return null;
        return new Ticket(p[0], v, Integer.parseInt(p[3]), Long.parseLong(p[4]),
                Long.parseLong(p[5]), Double.parseDouble(p[6]), p[7]);
    }
}
