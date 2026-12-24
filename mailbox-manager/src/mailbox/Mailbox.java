package mailbox;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;
import javax.swing.JOptionPane;

/**
 * Owns the folders and provides the console interface and local storage.
 * Run java mailbox.Mailbox for the menu or java mailbox.Mailbox --gui for the desktop view.
 */
public class Mailbox implements Serializable {
    private static final long serialVersionUID=1L;
    private static final Path SAVE=Paths.get("mailbox.obj");
    private static final Scanner INPUT=new Scanner(System.in);
    /** Permanent destination for new messages. */
    private Folder inbox=new Folder("Inbox");
    /** Permanent folder for deleted messages. */
    private Folder trash=new Folder("Trash");
    /** Custom folders in creation order. */
    private ArrayList<Folder> folders=new ArrayList<>();

    /** Active mailbox, initialized on startup. */
    public static Mailbox mailbox;

    /** Starts with two permanent, empty folders. */
    public Mailbox() {
        inbox.register();
        trash.register();
    }

    /**
     * Lists the available destinations.
     * @return Inbox and Trash followed by user folders in creation order
     */
    public ArrayList<Folder> allFolders() {
        ArrayList<Folder> result=new ArrayList<>();
        result.add(inbox);
        result.add(trash);
        result.addAll(folders);
        return result;
    }

    /**
     * Looks up a name without regard to case or surrounding spaces.
     * @param name folder to find
     * @return matching folder or null if absent
     */
    public Folder getFolder(String name) {
        if (name!=null) {
            for (Folder folder:allFolders()) {
                if (folder.getName().equalsIgnoreCase(name.trim())) {
                    return folder;
                }
            }
        }
        return null;
    }

    /**
     * Registers a new custom folder.
     * @param folder folder to add
     * @throws IllegalArgumentException if null or already named in this mailbox
     */
    public void addFolder(Folder folder) {
        if (folder==null||getFolder(folder.getName())!=null) {
            throw new IllegalArgumentException("Missing folder or duplicate name.");
        }
        folder.register();
        folders.add(folder);
    }

    /**
     * Removes a custom folder and its contents.
     * @param name folder to remove
     * @throws IllegalArgumentException for a missing or permanent folder
     */
    public void deleteFolder(String name) {
        Folder folder=getFolder(name);
        if (folder==null) {
            throw new IllegalArgumentException("Folder not found.");
        }
        if (!folders.remove(folder)) {
            throw new IllegalArgumentException("Inbox and Trash are permanent.");
        }
    }

    /**
     * Places a previously removed message in Trash.
     * @param email non-null message
     */
    public void deleteEmail(Email email) {
        trash.addEmail(email);
    }

    /** Permanently discards all messages in Trash. */
    public void clearTrash() {
        trash.setEmails(new ArrayList<>());
    }

    /**
     * Files an already detached message, using Inbox for an unknown target.
     * @param email non-null message
     * @param target destination in this mailbox, or null for Inbox
     */
    public void moveEmail(Email email, Folder target) {
        if (allFolders().contains(target)) {
            target.addEmail(email);
        } else {
            inbox.addEmail(email);
        }
    }

    /**
     * Moves one displayed message only after verifying its destination.
     * @param source current folder
     * @param index zero-based message position
     * @param target selected destination
     * @throws IllegalArgumentException for a missing destination
     * @throws IndexOutOfBoundsException for an invalid position in a transfer
     */
    void transfer(Folder source, int index, Folder target) {
        if (!allFolders().contains(target)) {
            throw new IllegalArgumentException("Folder not found. Move cancelled.");
        }
        if (source!=target) {
            Email email=source.removeEmail(index);
            if (target==trash) {
                deleteEmail(email);
            } else {
                moveEmail(email, target);
            }
        }
    }

    /**
     * Reads one complete line, retaining spaces in message fields.
     * @param prompt label to print
     * @return entered line
     * @throws NoSuchElementException on end of input
     */
    private static String read(String prompt) {
        System.out.print(prompt+": ");
        return INPUT.nextLine();
    }

    /**
     * Prompts for all five fields and adds the completed message to Inbox.
     * @throws NoSuchElementException if input ends during composition
     */
    public void composeEmail() {
        Email email=new Email(read("Enter recipient (To)"), read("Enter CC"),
            read("Enter BCC"), read("Enter subject line"), read("Enter body"));
        inbox.addEmail(email);
        System.out.println("Email successfully added to Inbox.");
    }

    /** Prints every valid folder choice, including the current folder. */
    private void listFolders() {
        for (Folder folder:allFolders()) {
            System.out.println(folder.getName());
        }
    }

    /**
     * Runs the folder menu until Return is selected.
     * @param folder open folder
     */
    private void open(Folder folder) {
        while (true) {
            ArrayList<Email> rows=folder.getEmails();
            System.out.println("\n"+folder.getName());
            if (rows.isEmpty()) {
                System.out.println(folder.getName()+" is empty.");
            } else {
                System.out.println("Index |         Time          | Subject");
                for (int i=0; i<rows.size(); i++) {
                    Email email=rows.get(i);
                    System.out.printf("%5d | %-21s | %s%n", i+1,
                        email.dateText(), email.getSubject());
                }
            }
            System.out.println("M - Move email   D - Delete email   V - View email");
            System.out.println("SA/SD - Subject ascending/descending");
            System.out.println("DA/DD - Date ascending/descending   R - Return");
            String op=read("Enter a user option").trim().toUpperCase(Locale.ROOT);
            if (op.equals("R")) {
                return;
            }
            if (op.matches("[SD][AD]")) {
                folder.setCurrentSortingMethod(op);
                continue;
            }
            if (!op.matches("[MDV]")) {
                System.out.println("Invalid option.");
                continue;
            }
            try {
                int number=Integer.parseInt(read("Enter email index").trim());
                if (number<1||number>rows.size()) {
                    throw new NumberFormatException();
                }
                int index=number-1;
                Email email=rows.get(index);
                if (op.equals("V")) {
                    System.out.println(email);
                } else {
                    Folder target=trash;
                    if (op.equals("M")) {
                        System.out.println("Folders:");
                        listFolders();
                        target=getFolder(read("Move to"));
                    }
                    transfer(folder, index, target);
                    System.out.println(email.getSubject()+" is in "+target.getName());
                }
            } catch (NumberFormatException ex) {
                System.out.println("Invalid email index.");
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    /** Repeats the main menu until quit or end of input. */
    private void runConsole() {
        while (true) {
            System.out.println("\nMailbox:\n--------");
            listFolders();
            System.out.println("A - Add folder    R - Remove folder    C - Compose email");
            System.out.println("F - Open folder   I - Open Inbox       T - Open Trash");
            System.out.println("E - Empty Trash   Q - Quit             G - Open GUI");
            try {
                switch (read("Enter a user option").trim().toUpperCase(Locale.ROOT)) {
                    case "A":
                        addFolder(new Folder(read("Enter folder name")));
                        break;
                    case "R":
                        deleteFolder(read("Enter folder name"));
                        break;
                    case "C":
                        composeEmail();
                        break;
                    case "F":
                        Folder selected=getFolder(read("Enter folder name"));
                        if (selected==null) {
                            throw new IllegalArgumentException("Folder not found.");
                        }
                        open(selected);
                        break;
                    case "I":
                        open(inbox);
                        break;
                    case "T":
                        open(trash);
                        break;
                    case "E":
                        int count=trash.getEmails().size();
                        clearTrash();
                        System.out.println(count+" item(s) successfully deleted.");
                        break;
                    case "G":
                        if (java.awt.GraphicsEnvironment.isHeadless()) {
                            System.out.println("A desktop is required.");
                            break;
                        }
                        MailboxGUI.showMailbox(this);
                        return;
                    case "Q":
                        saveConsole();
                        return;
                    default:
                        System.out.println("Invalid option.");
                }
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            } catch (NoSuchElementException ex) {
                saveConsole();
                return;
            }
        }
    }

    /**
     * Writes a complete temporary file before replacing the previous save.
     * @throws IOException if writing or replacing fails
     */
    void save() throws IOException {
        Path temp=Files.createTempFile(Paths.get("."), "mailbox-", ".tmp");
        try {
            try (ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(temp))) {
                out.writeObject(this);
            }
            Files.move(temp, SAVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    /** Reports whether the console session was saved successfully. */
    private void saveConsole() {
        try {
            save();
            System.out.println("Program successfully exited and mailbox saved.");
        } catch (IOException ex) {
            System.err.println("Save failed: "+ex.getMessage());
        }
    }

    /**
     * Restores the local mailbox, leaving unreadable saves untouched.
     * @param args optional --gui to launch the desktop interface directly
     */
    public static void main(String[] args) {
        boolean gui=args.length>0&&"--gui".equalsIgnoreCase(args[0])
            &&!java.awt.GraphicsEnvironment.isHeadless();
        if (Files.notExists(SAVE)) {
            mailbox=new Mailbox();
            System.out.println("Previous save not found, starting with an empty mailbox.");
        } else {
            try (ObjectInputStream in=new ObjectInputStream(Files.newInputStream(SAVE))) {
                Object saved=in.readObject();
                if (!(saved instanceof Mailbox)) {
                    throw new InvalidObjectException("Unexpected file contents");
                }
                mailbox=(Mailbox) saved;
                System.out.println("Mailbox loaded.");
            } catch (IOException | ClassNotFoundException ex) {
                String error="Cannot load mailbox.obj. Original kept. "+ex;
                System.err.println(error);
                if (gui) {
                    JOptionPane.showMessageDialog(null, error);
                }
                return;
            }
        }
        if (gui) {
            MailboxGUI.showMailbox(mailbox);
        } else {
            mailbox.runConsole();
        }
    }
}
