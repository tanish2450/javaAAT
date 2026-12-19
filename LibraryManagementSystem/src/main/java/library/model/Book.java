package library.model;

public class Book extends LibraryItem {
    private String author;
    private String category;
    private int totalCopies;
    private int availableCopies;

    public Book(String isbn, String title, String author, String category, int totalCopies, int availableCopies) {
        super(isbn, title);
        this.author = author;
        this.category = category;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
    }

    /** Overloaded constructor: new book with a category and all copies available. */
    public Book(String isbn, String title, String author, String category, int copies) {
        this(isbn, title, author, category, copies, copies);
    }

    /** Overloaded constructor: one copy, default category. */
    public Book(String isbn, String title, String author) {
        this(isbn, title, author, "General", 1, 1);
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    @Override
    public String getDescription() {
        return getTitle() + " by " + author + " (" + availableCopies + "/" + totalCopies + " available)";
    }
}
