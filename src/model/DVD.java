package model;

public class DVD extends LibraryItem {
    private final String director;
    private final int durationMinutes;

    public DVD(String id, String title, String director, int durationMinutes) {
        super(id, "DVD", title);
        this.director = requireText(director);
        this.durationMinutes = requirePositive(durationMinutes);
    }

    public String getDirector() {
        return director;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    @Override
    public long calculateLateFee(int days) {
        return 8L * Math.max(0, days);
    }

    @Override
    public String toFileString() {
        return formatRecord(director, durationMinutes);
    }

    @Override
    public String getDetails() {
        return "Director: " + director + " | " + durationMinutes + " min";
    }
}
