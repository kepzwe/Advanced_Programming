package model;

public class Book extends LibraryItem {
    private final String author;
    private final int pages;

    public Book(String id, String title, String author, int pages) {
        super(id, "Book", title);
        this.author = requireText(author);
        this.pages = requirePositive(pages);
    }

    public String getAuthor() {
        return author;
    }

    public int getPages() {
        return pages;
    }

    @Override
    public long calculateLateFee(int days) {
        return 5L * Math.max(0, days);
    }

    @Override
    public String toFileString() {
        return formatRecord(author, pages);
    }

    @Override
    public String getDetails() {
        return "Author: " + author + " | " + pages + " pages";
    }
}
