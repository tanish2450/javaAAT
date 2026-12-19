package library.model;

/** Enumeration holding the borrowing rules for each kind of member. */
public enum MemberType {
    STUDENT(3, 14),
    FACULTY(8, 30);

    private final int maxBooks;
    private final int loanDays;

    MemberType(int maxBooks, int loanDays) {
        this.maxBooks = maxBooks;
        this.loanDays = loanDays;
    }

    public int getMaxBooks() { return maxBooks; }
    public int getLoanDays() { return loanDays; }
}
