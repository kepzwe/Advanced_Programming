package storage;

import model.Book;
import model.DVD;
import model.LibraryItem;
import model.Magazine;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FileStorage {
    private final File directory = new File("data");
    private final File itemsFile = new File(directory, "items.txt");
    private final File logFile = new File(directory, "logs.txt");

    public FileStorage() throws IOException {
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Could not create the data folder.");
        }
        itemsFile.createNewFile();
        logFile.createNewFile();
    }

    public List<LibraryItem> loadItems() throws IOException {
        List<LibraryItem> items = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(itemsFile))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    items.add(parseItem(line));
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid record in items.txt at line " + lineNumber
                            + ". " + e.getMessage(), e);
                }
            }
        }
        return items;
    }

    private LibraryItem parseItem(String line) {
        List<String> fields = readFields(line);
        if (fields.size() != 7) {
            throw new IllegalArgumentException("Expected seven fields.");
        }

        String id = fields.get(1);
        String title = fields.get(2);
        String name = fields.get(3);
        int number = Integer.parseInt(fields.get(4));
        LibraryItem item;
        switch (fields.get(0)) {
            case "Book":
                item = new Book(id, title, name, number);
                break;
            case "Magazine":
                item = new Magazine(id, title, name, number);
                break;
            case "DVD":
                item = new DVD(id, title, name, number);
                break;
            default:
                throw new IllegalArgumentException("Unknown item type.");
        }

        String available = fields.get(5);
        String borrower = fields.get(6);
        if (available.equals("false")) {
            item.borrow(borrower);
        } else if (!available.equals("true") || !borrower.isEmpty()) {
            throw new IllegalArgumentException("Invalid loan status.");
        }
        return item;
    }

    // Commas inside quotes are part of the field. Two quotes represent one literal quote.
    private List<String> readFields(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (ch == ',' && !quoted) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(ch);
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("Missing closing quote.");
        }
        fields.add(field.toString());
        return fields;
    }

    public void saveItems(List<LibraryItem> items) throws IOException {
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(itemsFile)))) {
            for (LibraryItem item : items) {
                writer.println(item.toFileString());
            }
            if (writer.checkError()) {
                throw new IOException("Could not save items.txt.");
            }
        }
    }

    public void appendLog(String message) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(logFile, true))) {
            writer.write(new Date() + " | " + message);
            writer.newLine();
        }
    }
}
