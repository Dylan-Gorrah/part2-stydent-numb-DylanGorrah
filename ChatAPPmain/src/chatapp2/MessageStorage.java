package chatapp2;

/**
 * MessageStorage — handles writing messages to a JSON file on disk.
 *
 * Uses Java's built-in FileWriter to append one JSON line per stored message.
 * No external library needed — just standard java.io.
 */

import java.io.FileWriter;
import java.io.IOException;

public class MessageStorage {

    private static final String FILE_NAME = "messages.json";

    /**
     * Appends the given message to messages.json as a single JSON line.
     * FileWriter with append=true never overwrites old messages.
     */
    public static void storeMessage(Message message) {
        try (FileWriter writer = new FileWriter(FILE_NAME, true)) {
            writer.write(message.toJson() + System.lineSeparator());
            System.out.println("   Message saved to " + FILE_NAME);
        } catch (IOException e) {
            System.err.println("   Could not save message: " + e.getMessage());
        }
    }
}
