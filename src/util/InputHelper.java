package util;

import java.util.Scanner;

public class InputHelper {
    private final Scanner scanner = System.console() == null
            ? new Scanner(System.in, "UTF-8")
            : new Scanner(System.console().reader());

    public static class Cancelled extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private String readLine(String prompt) {
        ConsoleView.prompt(prompt);
        String value = scanner.nextLine().trim();
        if (value.equalsIgnoreCase("/back")) {
            throw new Cancelled();
        }
        return value;
    }

    public int readMenuChoice(boolean viewingResults) {
        String prompt = viewingResults
                ? "[Enter] Main menu    [1-8] Next action"
                : "Choose an option [1-8]    [C] Toggle colors";
        while (true) {
            String key = readLine(prompt);
            if (viewingResults && key.isEmpty()) {
                return 0;
            }
            if (key.equalsIgnoreCase("c")) {
                ConsoleView.toggleColors();
                return 0;
            }
            if (key.length() == 1 && "12345678".contains(key)) {
                return Integer.parseInt(key);
            }
            ConsoleView.error("Choose a number from 1 to 8.");
        }
    }

    public String readNonEmptyString(String prompt) {
        return readText(prompt, null);
    }

    public String readText(String prompt, String current) {
        if (current != null) {
            prompt += " [" + current + "]";
        }
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            if (current != null) {
                return current;
            }
            ConsoleView.error("This field cannot be empty.");
        }
    }

    public int readInt(String prompt, int min, int max) {
        return readInt(prompt, min, max, null);
    }

    public int readInt(String prompt, int min, int max, Integer current) {
        while (true) {
            String input = readText(prompt, current == null ? null : current.toString());
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
                if (max == Integer.MAX_VALUE) {
                    ConsoleView.error("Enter " + min + " or more.");
                } else {
                    ConsoleView.error("Enter a number between " + min + " and " + max + ".");
                }
            } catch (NumberFormatException e) {
                ConsoleView.error("Enter a valid whole number.");
            }
        }
    }

    public boolean confirm(String prompt) {
        while (true) {
            String reply = readLine(prompt + " [y/N]");
            if (reply.isEmpty() || reply.equalsIgnoreCase("n") || reply.equalsIgnoreCase("no")) {
                return false;
            }
            if (reply.equalsIgnoreCase("y") || reply.equalsIgnoreCase("yes")) {
                return true;
            }
            ConsoleView.error("Enter y or n.");
        }
    }
}
