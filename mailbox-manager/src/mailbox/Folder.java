package mailbox;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Objects;

/** A named list kept in the user's chosen order, initially newest first. */
public final class Folder implements Serializable {
    private static final long serialVersionUID=1L;
    /** Messages in display order. */
    private ArrayList<Email> emails=new ArrayList<>();
    /** Trimmed display name. */
    private String name;
    /** Sort field and direction retained across sessions. */
    private String currentSortingMethod="DD";
    /** Whether the name has been locked. */
    private boolean registered;

    /**
     * Creates an empty folder.
     * @param name display name
     * @throws IllegalArgumentException for a missing or blank name
     */
    public Folder(String name) {
        setName(name);
    }

    /**
     * Returns the trimmed folder name.
     * @return the trimmed folder name
     */
    public String getName() {
        return name;
    }

    /**
     * Names a folder before it is added to a mailbox.
     * @param name proposed display name
     * @throws IllegalStateException if registered, to preserve unique names
     * @throws IllegalArgumentException for a missing or blank name
     */
    public void setName(String name) {
        if (registered) {
            throw new IllegalStateException("Registered folders cannot be renamed.");
        }
        if (name==null||name.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter a folder name.");
        }
        this.name=name.trim();
    }

    /** Locks the name when the mailbox accepts this folder. */
    void register() {
        registered=true;
    }

    /**
     * Returns a shallow copy in display order.
     * @return a shallow copy in display order
     */
    public ArrayList<Email> getEmails() {
        return new ArrayList<>(emails);
    }

    /**
     * Replaces the contents and restores the selected order.
     * @param messages list to copy
     * @throws NullPointerException for a null list or message
     */
    public void setEmails(ArrayList<Email> messages) {
        messages.forEach(Objects::requireNonNull);
        emails=new ArrayList<>(messages);
        emails.sort(order());
    }

    /**
     * Returns the active sorting code.
     * @return SA, SD, DA or DD (subject/date and ascending/descending)
     */
    public String getCurrentSortingMethod() {
        return currentSortingMethod;
    }

    /**
     * Changes the order of existing and future messages.
     * @param code SA, SD, DA or DD
     * @throws IllegalArgumentException for an unknown code
     */
    public void setCurrentSortingMethod(String code) {
        if (code==null||!code.matches("[SD][AD]")) {
            throw new IllegalArgumentException("Unknown sort order.");
        }
        currentSortingMethod=code;
        emails.sort(order());
    }

    /**
     * Returns a comparator for the active sort code.
     * @return a comparator for the active sort code
     */
    private Comparator<Email> order() {
        Comparator<Email> byKey;
        if (currentSortingMethod.startsWith("S")) {
            byKey=Comparator.comparing(Email::getSubject, String.CASE_INSENSITIVE_ORDER);
        } else {
            byKey=Comparator.comparing(Email::getTimestamp);
        }
        if (currentSortingMethod.endsWith("D")) {
            return byKey.reversed();
        }
        return byKey;
    }

    /**
     * Inserts after equal keys using binary search, preserving tie order.
     * @param email message to insert
     * @throws NullPointerException if email is null
     */
    public void addEmail(Email email) {
        Objects.requireNonNull(email);
        Comparator<Email> comparator=order();
        int low=0;
        int high=emails.size();
        while (low<high) {
            int mid=(low+high)>>>1;
            if (comparator.compare(emails.get(mid), email)<=0) {
                low=mid+1;
            } else {
                high=mid;
            }
        }
        emails.add(low, email);
    }

    /**
     * Removes one message. The console converts its one-based input first.
     * @param index zero-based position
     * @return the removed message
     * @throws IndexOutOfBoundsException if the position does not exist
     */
    public Email removeEmail(int index) {
        return emails.remove(index);
    }

    /** Sorts by subject in ascending order. */
    public void sortBySubjectAscending() {
        setCurrentSortingMethod("SA");
    }

    /** Sorts by subject in descending order. */
    public void sortBySubjectDescending() {
        setCurrentSortingMethod("SD");
    }

    /** Sorts by date in ascending order. */
    public void sortByDateAscending() {
        setCurrentSortingMethod("DA");
    }

    /** Sorts by date in descending order. */
    public void sortByDateDescending() {
        setCurrentSortingMethod("DD");
    }
}
