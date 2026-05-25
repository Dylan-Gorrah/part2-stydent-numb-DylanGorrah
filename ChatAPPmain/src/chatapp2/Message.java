package chatapp2;

/**
 * Message — represents one chat message.
 *
 * Contains all 7 methods required by Part 2:
 *   checkMessageID()      — validates the auto-generated ID
 *   checkRecipientCell()  — validates the recipient number
 *   createMessageHash()   — builds the hash code
 *   sentMessage()         — send / discard / store choice
 *   printMessages()       — static: prints a list of messages, returns String
 *   returnTotalMessages() — static: returns the session sent-count
 *   storeMessage()        — saves this message to a JSON file
 */

import java.util.List;
import java.util.Random;

public class Message {

    // ── Fields ──────────────────────────────────────────────────────────────
    private final String messageId;
    private final int    messageNumber;
    private final String recipient;
    private final String content;
    private final String messageHash;

    private static int totalMessagesSent = 0;

    private static final Random random = new Random();

    // ── Constructor ─────────────────────────────────────────────────────────

    public Message(int messageNumber, String recipient, String content) {
        this.messageNumber = messageNumber;
        this.recipient     = recipient;
        this.content       = content;
        this.messageId     = generateMessageId();
        this.messageHash   = createMessageHash();
    }

    // ────────────────────────────────────────────────────────────────────────
    // THE 7 REQUIRED METHODS
    // ────────────────────────────────────────────────────────────────────────

    public boolean checkMessageID() {
        return messageId != null && messageId.length() <= 10;
    }

    public String checkRecipientCell() {
        if (recipient == null || recipient.isEmpty())
            return "Cell phone number is incorrectly formatted.";

        if (recipient.startsWith("+") && recipient.length() >= 10 && recipient.length() <= 13) {
            String digits = recipient.substring(1);
            if (digits.matches("\\d+"))
                return "Cell phone number successfully captured.";
        }
        return "Cell phone number does not contain international code or is invalid.";
    }

    public String createMessageHash() {
        if (messageId == null || messageId.length() < 2) return "";

        String firstTwoId = messageId.substring(0, 2);

        String[] words = content.trim().split("\\s+");
        if (words.length == 0) return firstTwoId + ":" + messageNumber + ":";

        String firstWord = words[0].replaceAll("[^a-zA-Z]", "").toUpperCase();
        String lastWord  = words[words.length - 1].replaceAll("[^a-zA-Z]", "").toUpperCase();

        return String.format("%s:%d:%s%s", firstTwoId, messageNumber, firstWord, lastWord);
    }

    public String sentMessage(int choice) {
        return switch (choice) {
            case 1 -> {
                totalMessagesSent++;
                yield "Message successfully sent.";
            }
            case 2 -> "Press 0 to delete the message.";
            case 3 -> "Message successfully stored.";
            default -> "Invalid option selected.";
        };
    }

    public static String printMessages(List<Message> messages) {
        if (messages == null || messages.isEmpty()) return "No messages to display.";

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < messages.size(); i++) {
            Message m = messages.get(i);
            sb.append(String.format(" %d. ID: %s | Hash: %s | To: %s | \"%s\"%n",
                    i + 1,
                    m.getMessageId(),
                    m.getMessageHash(),
                    m.getRecipient(),
                    truncate(m.getContent(), 60)));
        }
        return sb.toString().trim();
    }

    public static int returnTotalMessages() {
        return totalMessagesSent;
    }

    public void storeMessage() {
        MessageStorage.storeMessage(this);
    }

    // ────────────────────────────────────────────────────────────────────────
    // EXTRA HELPERS used by ChatApp
    // ────────────────────────────────────────────────────────────────────────

    public String checkMessageLength() {
        if (content.length() <= ChatApp.MAX_MESSAGE_LENGTH)
            return "Message ready to send.";
        int excess = content.length() - ChatApp.MAX_MESSAGE_LENGTH;
        return "Message exceeds " + ChatApp.MAX_MESSAGE_LENGTH
                + " characters by " + excess + "; please reduce the size.";
    }

    public boolean isValid() {
        return checkRecipientCell().contains("successfully")
                && checkMessageLength().contains("ready");
    }

    public String printMessage() {
        return String.format(
                " ID       : %s%n Hash     : %s%n Recipient: %s%n Message  : %s",
                messageId, messageHash, recipient, content);
    }

    public String toJson() {
        return String.format(
                "{\"messageID\":\"%s\",\"messageNumber\":%d,\"recipient\":\"%s\","
                        + "\"message\":\"%s\",\"hash\":\"%s\",\"timestamp\":\"%s\"}",
                messageId,
                messageNumber,
                recipient,
                content.replace("\"", "\\\""),
                messageHash,
                java.time.LocalDateTime.now());
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private String generateMessageId() {
        long id = 1_000_000_000L + (long)(random.nextDouble() * 9_000_000_000L);
        return String.valueOf(id);
    }

    private static String truncate(String s, int maxLen) {
        if (s.length() <= maxLen) return s;
        return s.substring(0, maxLen - 3) + "...";
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public String getMessageId()    { return messageId; }
    public int    getMessageNumber(){ return messageNumber; }
    public String getRecipient()    { return recipient; }
    public String getContent()      { return content; }
    public String getMessageHash()  { return messageHash; }

    public static int getTotalMessagesSent() { return totalMessagesSent; }

    static void resetTotalMessagesSent() { totalMessagesSent = 0; }
}
