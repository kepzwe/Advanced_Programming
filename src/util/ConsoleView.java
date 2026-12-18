package util;

import model.LibraryItem;

import java.util.List;

public class ConsoleView {
    private static boolean colorsEnabled = System.getenv("NO_COLOR") == null;
    private static final String CYAN = "\033[36m";
    private static final String GREEN = "\033[32m";
    private static final String YELLOW = "\033[33m";
    private static final String RED = "\033[31m";
    private static final String RESET = "\033[0m";
    private static final int WIDTH = 56;

    public static void toggleColors() {
        colorsEnabled = !colorsEnabled;
    }

    private static String color(String code, String text) {
        return colorsEnabled ? code + text + RESET : text;
    }

    private static String option(int key, String label) {
        return "  " + color(CYAN, "[" + key + "]") + "  " + String.format("%-21s", label);
    }

    public static void menu(int total, int available) {
        String title = "── LIBRARY MANAGEMENT SYSTEM ";
        String side = color(CYAN, "│");
        System.out.println();
        System.out.println(color(CYAN, "┌" + title + "─".repeat(WIDTH - title.length()) + "┐"));
        System.out.println(side + String.format("  %-15s", "Total " + total)
                + color(GREEN, String.format("%-21s", "Available " + available))
                + color(YELLOW, String.format("%-18s", "On loan " + (total - available))) + side);
        System.out.println(color(CYAN, "├" + "─".repeat(WIDTH) + "┤"));
        System.out.println(side + option(1, "Add item") + option(5, "Delete item") + side);
        System.out.println(side + option(2, "List all items") + option(6, "Borrow item") + side);
        System.out.println(side + option(3, "Search") + option(7, "Return item") + side);
        System.out.println(side + option(4, "Update item") + option(8, "Save and exit") + side);
        System.out.println(color(CYAN, "└" + "─".repeat(WIDTH) + "┘"));
    }

    public static void heading(String title) {
        System.out.println(color(CYAN, "\n  ── " + title + " ──"));
    }

    public static void action(String title) {
        System.out.println(color(CYAN, "\n  ── " + title + " ──") + "    /back to cancel");
    }

    public static void showItems(List<LibraryItem> items) {
        if (items.isEmpty()) {
            notice("No items found.");
            return;
        }
        int idWidth = 8;
        for (LibraryItem item : items) {
            idWidth = Math.max(idWidth, item.getId().length() + 2);
        }
        String columns = "  %-" + idWidth + "s%-11s";
        String indent = " ".repeat(idWidth + 25);
        System.out.println(color(CYAN, String.format(columns + "%-12s%s", "ID", "TYPE", "STATUS", "TITLE")));
        System.out.println(color(CYAN, "  " + "─".repeat(WIDTH)));
        for (LibraryItem item : items) {
            String label = item.isAvailable() ? "Available" : "On loan";
            String status = color(item.isAvailable() ? GREEN : YELLOW, String.format("%-12s", label));
            System.out.printf(columns + "%s%s%n", item.getId(), item.getType(), status, item.getTitle());
            System.out.println(indent + item.getDetails());
            if (!item.isAvailable()) {
                System.out.println(indent + "Borrower: " + item.getBorrower());
            }
        }
    }

    public static void prompt(String label) {
        System.out.print("  " + label + color(CYAN, " > "));
    }

    public static void success(String message) {
        System.out.println(color(GREEN, "  [OK] ") + message);
    }

    public static void notice(String message) {
        System.out.println(color(YELLOW, "  [!] ") + message);
    }

    public static void error(String message) {
        System.out.println(color(RED, "  [Error] ") + message);
    }
}
