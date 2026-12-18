package model;

public class Magazine extends LibraryItem {
    private final String publisher;
    private final int issueNumber;

    public Magazine(String id, String title, String publisher, int issueNumber) {
        super(id, "Magazine", title);
        this.publisher = requireText(publisher);
        this.issueNumber = requirePositive(issueNumber);
    }

    public String getPublisher() {
        return publisher;
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    @Override
    public long calculateLateFee(int days) {
        return 3L * Math.max(0, days);
    }

    @Override
    public String toFileString() {
        return formatRecord(publisher, issueNumber);
    }

    @Override
    public String getDetails() {
        return "Publisher: " + publisher + " | Issue " + issueNumber;
    }
}
