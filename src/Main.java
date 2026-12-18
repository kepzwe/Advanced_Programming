import model.Book;
import model.DVD;
import model.LibraryItem;
import model.Magazine;
import service.LibraryService;
import storage.FileStorage;
import util.ConsoleView;
import util.InputHelper;

import java.io.IOException;
import java.io.PrintStream;
import java.util.List;
import java.util.NoSuchElementException;

public class Main {
    private final InputHelper input = new InputHelper();
    private final LibraryService library;

    public Main(LibraryService library) {
        this.library = library;
    }

    public static void main(String[] args) {
        try {
            // Use the same encoding for redirected input and output on Windows.
            if (System.console() == null) {
                System.setOut(new PrintStream(System.out, true, "UTF-8"));
            }
            LibraryService library = new LibraryService(new FileStorage());
            new Main(library).run();
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Library error: " + e.getMessage());
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed.");
        }
    }

    private void run() throws IOException {
        boolean viewingResults = false;
        while (true) {
            if (!viewingResults) {
                ConsoleView.menu(library.getItemCount(), library.getAvailableCount());
            }
            try {
                int choice = input.readMenuChoice(viewingResults);
                viewingResults = false;
                switch (choice) {
                    case 0:
                        break;
                    case 1:
                        addItem();
                        break;
                    case 2:
                        ConsoleView.heading("All items");
                        ConsoleView.showItems(library.listAll());
                        viewingResults = true;
                        break;
                    case 3:
                        ConsoleView.showItems(search("Search"));
                        viewingResults = true;
                        break;
                    case 4:
                        updateItem(selectItem("Update item"));
                        break;
                    case 5:
                        deleteItem(selectItem("Delete item"));
                        break;
                    case 6:
                        borrowItem(selectItem("Borrow item"));
                        break;
                    case 7:
                        returnItem(selectItem("Return item"));
                        break;
                    case 8:
                        library.save();
                        ConsoleView.success("Library saved. Goodbye!");
                        return;
                }
            } catch (InputHelper.Cancelled e) {
                viewingResults = false;
                ConsoleView.notice("Cancelled. No changes made.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                ConsoleView.error(e.getMessage());
            }
        }
    }

    private void addItem() throws IOException {
        ConsoleView.action("Add item");
        String[] types = {"Book", "Magazine", "DVD"};
        int choice = input.readInt("[1] Book   [2] Magazine   [3] DVD", 1, 3);
        String id = input.readNonEmptyString("Item ID");
        while (library.hasId(id)) {
            ConsoleView.error("ID " + id + " is already in use. Choose another ID.");
            id = input.readNonEmptyString("Item ID");
        }
        LibraryItem item = readDetails(id, types[choice - 1], null);
        library.addItem(item);
        ConsoleView.success("Added " + item.getTitle() + " (" + item.getId() + ").");
    }

    private LibraryItem readDetails(String id, String type, LibraryItem current) {
        String title = input.readText("Title", current == null ? null : current.getTitle());
        switch (type) {
            case "Book":
                Book book = (Book) current;
                String author = input.readText("Author", book == null ? null : book.getAuthor());
                int pages = input.readInt("Pages", 1, Integer.MAX_VALUE,
                        book == null ? null : book.getPages());
                return new Book(id, title, author, pages);
            case "Magazine":
                Magazine magazine = (Magazine) current;
                String publisher = input.readText("Publisher", magazine == null ? null : magazine.getPublisher());
                int issue = input.readInt("Issue number", 1, Integer.MAX_VALUE,
                        magazine == null ? null : magazine.getIssueNumber());
                return new Magazine(id, title, publisher, issue);
            case "DVD":
                DVD dvd = (DVD) current;
                String director = input.readText("Director", dvd == null ? null : dvd.getDirector());
                int minutes = input.readInt("Duration in minutes", 1, Integer.MAX_VALUE,
                        dvd == null ? null : dvd.getDurationMinutes());
                return new DVD(id, title, director, minutes);
            default:
                throw new IllegalArgumentException("Unknown item type.");
        }
    }

    private List<LibraryItem> search(String action) {
        ConsoleView.action(action);
        if (library.getItemCount() == 0) {
            throw new IllegalStateException("The library is empty. Choose 1 to add an item.");
        }
        String query = input.readNonEmptyString("Item ID or title");
        if (library.hasId(query)) {
            return List.of(library.findById(query));
        }
        return library.searchByTitle(query);
    }

    private LibraryItem selectItem(String action) {
        List<LibraryItem> matches = search(action);
        if (matches.isEmpty()) {
            throw new IllegalArgumentException("No matching item found.");
        }
        ConsoleView.showItems(matches);
        if (matches.size() == 1) {
            return matches.get(0);
        }
        while (true) {
            String id = input.readNonEmptyString("Choose an ID from the results");
            if (library.hasId(id)) {
                LibraryItem item = library.findById(id);
                if (matches.contains(item)) {
                    return item;
                }
            }
            ConsoleView.error("Choose one of the IDs shown above.");
        }
    }

    private void updateItem(LibraryItem item) throws IOException {
        String action = item.isAvailable() ? "Borrow item" : "Return item";
        int choice = input.readInt("[1] Edit details   [2] " + action, 1, 2);
        if (choice == 1) {
            System.out.println("  Press Enter to keep a value in brackets.");
            LibraryItem updated = readDetails(item.getId(), item.getType(), item);
            library.updateItem(updated);
            ConsoleView.success("Updated " + updated.getTitle() + " (" + updated.getId() + ").");
        } else if (item.isAvailable()) {
            borrowItem(item);
        } else {
            returnItem(item);
        }
    }

    private void deleteItem(LibraryItem item) throws IOException {
        String label = item.getTitle() + " (" + item.getId() + ")";
        if (input.confirm("Delete " + label + "?")) {
            library.deleteItem(item.getId());
            ConsoleView.success("Deleted " + label + ".");
        } else {
            ConsoleView.notice("Item kept.");
        }
    }

    private void borrowItem(LibraryItem item) throws IOException {
        if (!item.isAvailable()) {
            ConsoleView.notice("This item is already on loan to " + item.getBorrower() + ".");
            return;
        }
        String member = input.readNonEmptyString("Member name");
        library.borrowItem(item.getId(), member);
        ConsoleView.success(item.getTitle() + " is now on loan to " + member + ".");
    }

    private void returnItem(LibraryItem item) throws IOException {
        if (item.isAvailable()) {
            ConsoleView.notice("This item is already available.");
            return;
        }
        int days = input.readInt("Days late (0 if on time)", 0, Integer.MAX_VALUE);
        long fee = library.returnItem(item.getId(), days);
        ConsoleView.success(item.getTitle() + " returned. Late fee: " + fee + " TL");
    }
}
