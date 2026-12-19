package library.model;

/** Abstract parent for anything the library owns. */
public abstract class LibraryItem {
    private String id;
    private String title;

    protected LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    /** Each kind of item describes itself differently (polymorphism). */
    public abstract String getDescription();

    @Override
    public String toString() { return getDescription(); }
}
