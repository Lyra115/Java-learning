package mailbox;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/** Desktop mailbox with sortable headers and direct actions on every row. */
public class MailboxGUI {
    private final Mailbox box;
    private final JFrame window=new JFrame("Mailbox");
    private final JPanel folders=new JPanel(new GridLayout(0, 1, 0, 5));
    private final JPanel rows=new JPanel(new GridLayout(0, 1));
    private final JScrollPane scroll=new JScrollPane(rows);
    private final JLabel title=new JLabel();
    private Folder current;

    /**
     * Creates a desktop view on the Swing event thread.
     * @param box active mailbox shared with the console
     */
    public static void showMailbox(Mailbox box) {
        SwingUtilities.invokeLater(()->new MailboxGUI(box).window.setVisible(true));
    }

    /**
     * Starts directly in graphical mode.
     * @param args unused command line arguments
     */
    public static void main(String[] args) {
        Mailbox.main(new String[]{"--gui"});
    }

    /**
     * Builds the navigation panel and scrolling message list.
     * @param box loaded mailbox
     */
    private MailboxGUI(Mailbox box) {
        this.box=box;
        current=box.getFolder("Inbox");
        window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                quit();
            }
        });
        JPanel root=new JPanel(new BorderLayout(16, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));
        window.setContentPane(root);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setForeground(new Color(26, 65, 95));
        JPanel top=new JPanel(new BorderLayout());
        top.add(title);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(button("Compose", this::compose));
        actions.add(button("Add folder", this::add));
        actions.add(button("Remove folder", this::remove));
        actions.add(button("Empty Trash", this::empty));
        actions.add(button("Save & Quit", this::quit));
        top.add(actions, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        JPanel side=new JPanel(new BorderLayout());
        side.add(folders, BorderLayout.NORTH);
        JScrollPane navigation=new JScrollPane(side);
        navigation.setPreferredSize(new Dimension(175, 0));
        root.add(navigation, BorderLayout.WEST);
        JPanel list=new JPanel(new BorderLayout());
        list.setBackground(Color.WHITE);
        list.add(rows, BorderLayout.NORTH);
        scroll.setViewportView(list);
        scroll.getVerticalScrollBar().setUnitIncrement(32);
        root.add(scroll);
        window.setMinimumSize(new Dimension(920, 440));
        window.setSize(1060, 630);
        window.setLocationRelativeTo(null);
        refresh();
    }

    /**
     * Makes a plain text button, including for user-provided subjects.
     * @param text button caption
     * @param action operation on click
     * @return configured button
     */
    private JButton button(String text, Runnable action) {
        JButton result=new JButton();
        result.putClientProperty("html.disable", Boolean.TRUE);
        result.setText(text);
        result.setFocusPainted(true);
        result.addActionListener(event->action.run());
        return result;
    }

    /**
     * Chooses the clicked field and reverses the previous direction,
     * even when switching columns.
     * @param key S for subject or D for date
     */
    private void sort(String key) {
        String old=current.getCurrentSortingMethod();
        if (old.endsWith("A")) {
            current.setCurrentSortingMethod(key+"D");
        } else {
            current.setCurrentSortingMethod(key+"A");
        }
        refresh();
    }

    /**
     * Marks the active column with its current direction.
     * @param key sort field code
     * @param label header caption
     * @return clickable header
     */
    private JButton header(String key, String label) {
        String code=current.getCurrentSortingMethod();
        if (code.startsWith(key)) {
            if (code.endsWith("A")) {
                label+="  \u25B2";
            } else {
                label+="  \u25BC";
            }
        }
        return button(label, ()->sort(key));
    }

    /**
     * Aligns a flexible subject column with fixed date and action columns.
     * @param subject subject button
     * @param date date component
     * @param actions row controls
     * @return aligned strip
     */
    private JPanel strip(JButton subject, JComponent date, JPanel actions) {
        JPanel line=new JPanel(new BorderLayout(4, 0));
        JPanel right=new JPanel(new BorderLayout(4, 0));
        subject.setHorizontalAlignment(SwingConstants.LEFT);
        date.setPreferredSize(new Dimension(190, 36));
        actions.setPreferredSize(new Dimension(175, 36));
        right.add(date);
        right.add(actions, BorderLayout.EAST);
        line.add(subject);
        line.add(right, BorderLayout.EAST);
        line.setPreferredSize(new Dimension(480, 40));
        return line;
    }

    /** Rebuilds row callbacks after every change so positions stay valid. */
    private void refresh() {
        folders.removeAll();
        rows.removeAll();
        title.putClientProperty("html.disable", Boolean.TRUE);
        title.setText(current.getName());
        for (Folder folder:box.allFolders()) {
            JButton link=button(folder.getName()+"  ("+folder.getEmails().size()
                +")", ()->{
                    current=folder;
                    refresh();
                });
            link.setHorizontalAlignment(SwingConstants.LEFT);
            if (folder==current) {
                link.setBackground(new Color(191, 222, 246));
            }
            folders.add(link);
        }
        JPanel caption=new JPanel(new GridLayout(1, 1));
        caption.add(new JLabel("Actions", SwingConstants.CENTER));
        scroll.setColumnHeaderView(strip(header("S", "Subject"), header("D", "Date"), caption));
        int position=0;
        for (Email email:current.getEmails()) {
            final int index=position++;
            String subject=email.getSubject();
            if (subject.isEmpty()) {
                subject="(No subject)";
            }
            JButton view=button(subject, ()->view(email));
            view.setBackground(Color.WHITE);
            view.setForeground(new Color(20, 77, 132));
            JPanel actions=new JPanel(new GridLayout(1, 2, 4, 0));
            actions.add(button("Move", ()->move(index)));
            actions.add(button("Delete", ()->{
                if (current==box.getFolder("Trash")) {
                    message("Already in Trash. Use Empty Trash to permanently clear it.");
                } else {
                    box.transfer(current, index, box.getFolder("Trash"));
                    refresh();
                }
            }));
            rows.add(strip(view, new JLabel(email.dateText(), SwingConstants.CENTER), actions));
        }
        if (position==0) {
            rows.add(new JLabel("This folder is empty.", SwingConstants.CENTER));
        }
        window.getContentPane().revalidate();
        window.getContentPane().repaint();
    }

    /** Prompts for a unique name and opens the new folder. */
    private void add() {
        String name=JOptionPane.showInputDialog(window, "Folder name");
        if (name!=null) {
            try {
                Folder folder=new Folder(name);
                box.addFolder(folder);
                current=folder;
                refresh();
            } catch (IllegalArgumentException ex) {
                message(ex.getMessage());
            }
        }
    }

    /** Confirms removal of the current custom folder and its contents. */
    private void remove() {
        if (current==box.getFolder("Inbox")||current==box.getFolder("Trash")) {
            message("Inbox and Trash are permanent.");
        } else if (confirm("Remove this folder and all its messages?")) {
            box.deleteFolder(current.getName());
            current=box.getFolder("Inbox");
            refresh();
        }
    }

    /** Clears Trash only after confirmation. */
    private void empty() {
        if (confirm("Permanently remove all messages in Trash?")) {
            box.clearTrash();
            refresh();
        }
    }

    /**
     * Offers all folders, including the source. Cancel leaves the row intact.
     * @param index zero-based row
     */
    private void move(int index) {
        String[] names=box.allFolders().stream().map(Folder::getName).toArray(String[]::new);
        String name=(String) JOptionPane.showInputDialog(window, "Destination folder",
            "Move email", JOptionPane.PLAIN_MESSAGE, null, names, current.getName());
        if (name!=null) {
            box.transfer(current, index, box.getFolder(name));
            refresh();
        }
    }

    /** Collects the five message fields in one cancellable form. */
    private void compose() {
        JPanel form=new JPanel(new BorderLayout(6, 6));
        JPanel fields=new JPanel(new GridLayout(0, 1, 0, 4));
        String[] labels={"To", "CC", "BCC", "Subject"};
        JTextField[] entries=new JTextField[labels.length];
        for (int i=0; i<labels.length; i++) {
            entries[i]=new JTextField(36);
            JPanel row=new JPanel(new BorderLayout());
            JLabel label=new JLabel(labels[i]);
            label.setPreferredSize(new Dimension(70, 26));
            label.setLabelFor(entries[i]);
            row.add(label, BorderLayout.WEST);
            row.add(entries[i]);
            fields.add(row);
        }
        form.add(fields, BorderLayout.NORTH);
        JTextArea body=new JTextArea(10, 42);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        JScrollPane pane=new JScrollPane(body);
        pane.setBorder(BorderFactory.createTitledBorder("Body"));
        form.add(pane);
        if (JOptionPane.showConfirmDialog(window, form, "Compose email",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)==JOptionPane.OK_OPTION) {
            current=box.getFolder("Inbox");
            current.addEmail(new Email(entries[0].getText(), entries[1].getText(),
                entries[2].getText(), entries[3].getText(), body.getText()));
            refresh();
        }
    }

    /**
     * Shows a selectable, read-only message including every header.
     * @param email selected message
     */
    private void view(Email email) {
        JTextArea text=new JTextArea(email.toString(), 16, 46);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setEditable(false);
        text.setCaretPosition(0);
        JOptionPane.showMessageDialog(window, new JScrollPane(text),
            "Email", JOptionPane.PLAIN_MESSAGE);
    }

    /**
     * Displays a notice.
     * @param text notice for the user
     */
    private void message(String text) {
        JOptionPane.showMessageDialog(window, text);
    }

    /**
     * Requests confirmation before discarding data.
     * @param text question to display
     * @return true only for an explicit Yes
     */
    private boolean confirm(String text) {
        return JOptionPane.showConfirmDialog(window, text, "Mailbox",
            JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }

    /** Keeps the window open if saving fails so the user can retry. */
    private void quit() {
        try {
            box.save();
            window.dispose();
        } catch (IOException ex) {
            message("Save failed: "+ex.getMessage());
        }
    }
}
