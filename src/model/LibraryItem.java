package model;

import java.util.Locale;

public abstract class LibraryItem {
    private final String id;
    private final String type;
    private final String title;
    private boolean available = true;
    private String borrower = "";

    protected LibraryItem(String id, String type, String title) {
        this.id = requireText(id).toUpperCase(Locale.ROOT);
        this.type = type;
        this.title = requireText(title);
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getBorrower() {
        return borrower;
    }

    public void borrow(String memberName) {
        if (!available) {
            throw new IllegalStateException("This item is already on loan to " + borrower + ".");
        }
        borrower = requireText(memberName);
        available = false;
    }

    public void returnItem() {
        if (available) {
            throw new IllegalStateException("This item is already available.");
        }
        borrower = "";
        available = true;
    }

    protected static String requireText(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("This field cannot be empty.");
        }
        return value.trim();
    }

    protected static int requirePositive(int value) {
        if (value < 1) {
            throw new IllegalArgumentException("Enter a positive number.");
        }
        return value;
    }

    private String quote(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    protected String formatRecord(String name, int number) {
        return type + "," + quote(id) + "," + quote(title) + "," + quote(name) + ","
                + number + "," + available + "," + quote(borrower);
    }

    public abstract String toFileString();

    public abstract long calculateLateFee(int days);

    public abstract String getDetails();

    @Override
    public String toString() {
        String status = available ? "Available" : "On loan to " + borrower;
        return id + " | " + type + " | " + title + " | " + getDetails() + " | " + status;
    }
}
