package service;

import model.LibraryItem;
import storage.FileStorage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class LibraryService {
    private final FileStorage storage;
    private final List<LibraryItem> items = new ArrayList<>();
    private final Map<String, LibraryItem> itemMap = new HashMap<>();
    private final Set<String> ids = new HashSet<>();

    public LibraryService(FileStorage storage) throws IOException {
        this.storage = storage;
        for (LibraryItem item : storage.loadItems()) {
            register(item);
        }
    }

    private void register(LibraryItem item) {
        if (!ids.add(item.getId())) {
            throw new IllegalArgumentException("ID " + item.getId() + " is already in use.");
        }
        items.add(item);
        itemMap.put(item.getId(), item);
    }

    public void addItem(LibraryItem item) throws IOException {
        register(item);
        saveChange("Added " + item.getId() + " | " + item.getTitle());
    }

    public boolean hasId(String id) {
        return ids.contains(id.trim().toUpperCase(Locale.ROOT));
    }

    public int getItemCount() {
        return items.size();
    }

    public int getAvailableCount() {
        int count = 0;
        for (LibraryItem item : items) {
            if (item.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    public LibraryItem findById(String id) {
        LibraryItem item = itemMap.get(id.trim().toUpperCase(Locale.ROOT));
        if (item == null) {
            throw new IllegalArgumentException("No item found with ID " + id + ".");
        }
        return item;
    }

    public List<LibraryItem> searchByTitle(String query) {
        List<LibraryItem> matches = new ArrayList<>();
        String keyword = query.trim();
        for (LibraryItem item : items) {
            String title = item.getTitle();
            // Compare in place so that "istanbul" also matches "İstanbul".
            for (int i = 0; i <= title.length() - keyword.length(); i++) {
                if (title.regionMatches(true, i, keyword, 0, keyword.length())) {
                    matches.add(item);
                    break;
                }
            }
        }
        return matches;
    }

    public List<LibraryItem> listAll() {
        Map<String, LibraryItem> sorted = new TreeMap<>();
        for (LibraryItem item : items) {
            String status = item.isAvailable() ? "Available" : "On loan";
            sorted.put(item.getType() + ":" + status + ":" + item.getId(), item);
        }
        return new ArrayList<>(sorted.values());
    }

    public void updateItem(LibraryItem updated) throws IOException {
        LibraryItem current = findById(updated.getId());
        if (!current.getType().equals(updated.getType())) {
            throw new IllegalArgumentException("The item type cannot be changed.");
        }
        if (!current.isAvailable()) {
            updated.borrow(current.getBorrower());
        }
        items.set(items.indexOf(current), updated);
        itemMap.put(updated.getId(), updated);
        saveChange("Updated " + updated.getId() + " | " + updated.getTitle());
    }

    public void deleteItem(String id) throws IOException {
        LibraryItem item = findById(id);
        items.remove(item);
        itemMap.remove(item.getId());
        ids.remove(item.getId());
        saveChange("Deleted " + item.getId() + " | " + item.getTitle());
    }

    public void borrowItem(String id, String memberName) throws IOException {
        LibraryItem item = findById(id);
        item.borrow(memberName);
        saveChange("Borrowed " + item.getId() + " | " + item.getBorrower());
    }

    public long returnItem(String id, int days) throws IOException {
        if (days < 0) {
            throw new IllegalArgumentException("Days late cannot be negative.");
        }
        LibraryItem item = findById(id);
        String borrower = item.getBorrower();
        long fee = item.calculateLateFee(days);
        item.returnItem();
        saveChange("Returned " + item.getId() + " | " + borrower + " | Late fee: " + fee + " TL");
        return fee;
    }

    public void save() throws IOException {
        storage.saveItems(items);
    }

    private void saveChange(String message) throws IOException {
        save();
        try {
            storage.appendLog(message);
        } catch (IOException e) {
            System.err.println("Item saved, but the log could not be updated.");
        }
    }
}
