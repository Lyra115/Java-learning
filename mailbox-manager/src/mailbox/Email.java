package mailbox;

import java.io.Serializable;
import java.util.GregorianCalendar;
import java.util.Objects;

/** A locally composed message with a creation time and three recipient lists. */
public final class Email implements Serializable {
    private static final long serialVersionUID=1L;
    /** Primary recipients. */
    private String to;
    /** Carbon copy recipients. */
    private String cc;
    /** Blind carbon copy recipients. */
    private String bcc;
    /** Subject displayed in the message list. */
    private String subject;
    /** Full message text. */
    private String body;
    /** Time of composition. */
    private GregorianCalendar timestamp;

    /** Creates a blank message dated now. */
    public Email() {
        this("", "", "", "", "");
    }

    /**
     * Creates a message dated now. Null text is stored as an empty string.
     * @param to primary recipients
     * @param cc carbon copy recipients
     * @param bcc blind carbon copy recipients
     * @param subject subject line
     * @param body message text
     */
    public Email(String to, String cc, String bcc, String subject, String body) {
        setTo(to);
        setCc(cc);
        setBcc(bcc);
        setSubject(subject);
        setBody(body);
        timestamp=new GregorianCalendar();
    }

    /**
     * Returns the primary recipients.
     * @return the primary recipients
     */
    public String getTo() {
        return to;
    }

    /**
     * Updates the primary recipients.
     * @param to new primary recipients, or null to clear
     */
    public void setTo(String to) {
        if (to==null) {
            this.to="";
        } else {
            this.to=to;
        }
    }

    /**
     * Returns the carbon copy recipients.
     * @return the carbon copy recipients
     */
    public String getCc() {
        return cc;
    }

    /**
     * Updates the carbon copy recipients.
     * @param cc new carbon copy recipients, or null to clear
     */
    public void setCc(String cc) {
        if (cc==null) {
            this.cc="";
        } else {
            this.cc=cc;
        }
    }

    /**
     * Returns the blind carbon copy recipients.
     * @return the blind carbon copy recipients
     */
    public String getBcc() {
        return bcc;
    }

    /**
     * Updates the blind carbon copy recipients.
     * @param bcc new blind carbon copy recipients, or null to clear
     */
    public void setBcc(String bcc) {
        if (bcc==null) {
            this.bcc="";
        } else {
            this.bcc=bcc;
        }
    }

    /**
     * Returns the subject line.
     * @return the subject line
     */
    public String getSubject() {
        return subject;
    }

    /**
     * Updates the subject line.
     * @param subject new subject line, or null to clear
     */
    public void setSubject(String subject) {
        if (subject==null) {
            this.subject="";
        } else {
            this.subject=subject;
        }
    }

    /**
     * Returns the message text.
     * @return the message text
     */
    public String getBody() {
        return body;
    }

    /**
     * Updates the message text.
     * @param body new message text, or null to clear
     */
    public void setBody(String body) {
        if (body==null) {
            this.body="";
        } else {
            this.body=body;
        }
    }

    /**
     * Returns an independent copy of the creation time.
     * @return an independent copy of the creation time
     */
    public GregorianCalendar getTimestamp() {
        return (GregorianCalendar) timestamp.clone();
    }

    /**
     * Copies the supplied creation time.
     * @param timestamp time to record
     * @throws NullPointerException if the time is null
     */
    public void setTimestamp(GregorianCalendar timestamp) {
        this.timestamp=(GregorianCalendar) Objects.requireNonNull(timestamp).clone();
    }

    /**
     * Returns the local date and time in a compact display format.
     * @return the local date and time in a compact display format
     */
    public String dateText() {
        return String.format(java.util.Locale.US, "%1$tr %1$tm/%1$td/%1$tY", timestamp);
    }

    /**
     * Returns all headers followed by the unabridged body.
     * @return all headers followed by the unabridged body
     */
    @Override
    public String toString() {
        return "To: "+to+"\nCC: "+cc+"\nBCC: "+bcc
            +"\nSubject: "+subject+"\nDate: "+dateText()+"\n\n"+body;
    }
}
