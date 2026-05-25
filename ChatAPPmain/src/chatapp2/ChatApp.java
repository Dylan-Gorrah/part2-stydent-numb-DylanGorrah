package chatapp2;

/**
 * QuickChat Console Application
 * Part 1: User Registration & Login
 * Part 2: Messaging System
 *
 * @author Your Name
 * @version 2.0
 */

import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ChatApp {

    // ── App-wide constants ──────────────────────────────────────────────────
    private static final String APP_NAME    = "QuickChat";
    private static final String APP_VERSION = "2.0";
    private static final String BORDER      = "========================================";
    private static final int    MAX_USERS   = 100;
    static final int MAX_MESSAGE_LENGTH     = 250;  // Message.java reads this

    // ── Shared objects ──────────────────────────────────────────────────────
    private static final Login   login   = new Login();
    private static final Scanner scanner = new Scanner(System.in);

    private static User currentLoggedInUser = null;

    // ── Entry point ─────────────────────────────────────────────────────────
    public static void main(String[] args) {
        displayAppHeader();
        runMainMenu();
        scanner.close();
    }

    // ────────────────────────────────────────────────────────────────────────
    // UI HELPERS
    // ────────────────────────────────────────────────────────────────────────

    private static void displayAppHeader() {
        System.out.println(BORDER);
        System.out.println("      Welcome to " + APP_NAME + " Console " + APP_VERSION);
        System.out.println(BORDER + "\n");
    }

    private static void runMainMenu() {
        boolean keepRunning = true;
        while (keepRunning) {
            displayMainMenu();
            int choice = getIntInput();
            switch (choice) {
                case 1 -> registerNewUser();
                case 2 -> performLogin();
                case 3 -> keepRunning = exitApplication();
                default -> System.out.println("❌ Invalid choice. Please enter 1, 2 or 3.");
            }
        }
    }

    private static void displayMainMenu() {
        System.out.println("\n" + BORDER.substring(0, 30));
        System.out.println("        🔐 MAIN MENU");
        System.out.println(BORDER.substring(0, 30));
        System.out.println(" 1  Register a new account");
        System.out.println(" 2  Login to existing account");
        System.out.println(" 3  Exit");
        System.out.print(">> Choose an option: ");
    }

    private static boolean exitApplication() {
        System.out.println("\nGoodbye! Thanks for using " + APP_NAME + ".");
        System.out.println(getCurrentTimestamp());
        return false;
    }

    // ────────────────────────────────────────────────────────────────────────
    // PART 1 — REGISTRATION & LOGIN
    // ────────────────────────────────────────────────────────────────────────

    private static void registerNewUser() {
        displaySectionHeader("New User Registration");

        String firstName = getNonEmptyInput("First name: ");
        String lastName  = getNonEmptyInput("Last name: ");
        String username  = getInput("Username (must contain '_' and max 5 characters): ");
        String password  = getInput("Password (min 8 chars, 1 capital, 1 number, 1 special): ");
        String phone     = getInput("Cell phone (+27... e.g. +27712345678): ");

        String result = login.registerUser(firstName, lastName, username, password, phone);

        if (result.contains("successful")) {
            System.out.println("✅ " + result);
        } else {
            System.out.println("❌ " + result);
        }
        System.out.println();
    }

    private static void performLogin() {
        displaySectionHeader("Login");

        String username = getInput("Username: ");
        String password = getInput("Password: ");

        boolean success = login.loginUser(username, password);
        String  message = login.returnLoginStatus(username, password);

        if (success) {
            System.out.println("✅ " + message);
            currentLoggedInUser = login.getUser(username);
            startChatApp();
        } else {
            System.out.println("❌ " + message);
        }
        System.out.println();
    }

    // ────────────────────────────────────────────────────────────────────────
    // PART 2 — CHAT / MESSAGING
    // ────────────────────────────────────────────────────────────────────────

    private static void startChatApp() {
        displayChatHeader();

        int maxMessages = getPositiveIntInput("How many messages do you wish to send? ");

        List<Message> sentMessages   = new ArrayList<>();
        List<Message> storedMessages = new ArrayList<>();
        int  messageCounter = 1;
        boolean quit        = false;

        while (!quit && messageCounter <= maxMessages) {
            displayChatMenu();
            int choice = getIntInput();

            switch (choice) {
                case 1 -> {
                    sendNewMessage(messageCounter, sentMessages, storedMessages);
                    messageCounter++;
                }
                case 2 -> displayRecentMessages(sentMessages);
                case 3 -> quit = true;
                default -> System.out.println("❌ Invalid option. Please enter 1, 2, or 3.");
            }
        }

        displayChatSummary(sentMessages, storedMessages);
        currentLoggedInUser = null;
    }

    private static void displayChatHeader() {
        System.out.println("\n" + BORDER);
        System.out.println("      QuickChat Messaging");
        System.out.println("      Logged in as: "
                + currentLoggedInUser.firstName + " " + currentLoggedInUser.lastName);
        System.out.println(BORDER + "\n");
    }

    private static void displayChatMenu() {
        System.out.println("\n" + "─".repeat(30));
        System.out.println("        CHAT MENU");
        System.out.println("─".repeat(30));
        System.out.println(" 1  Send a new message");
        System.out.println(" 2  View recent messages");
        System.out.println(" 3  Logout");
        System.out.print(">> Choose an option: ");
    }

    private static void sendNewMessage(int messageCounter,
                                       List<Message> sentMessages,
                                       List<Message> storedMessages) {
        System.out.println("\nNew Message #" + messageCounter);
        System.out.println("─".repeat(40));

        String recipient = getInput("Recipient phone number (e.g. +27718693002): ");
        String content   = getInput("Your message (max " + MAX_MESSAGE_LENGTH + " chars): ");

        Message message = new Message(messageCounter, recipient, content);

        System.out.println("\nValidating...");
        System.out.println("  " + message.checkRecipientCell());
        System.out.println("  " + message.checkMessageLength());

        if (!message.isValid()) {
            System.out.println("\n❌ Validation failed. Message not created.");
            return;
        }

        System.out.println("\nMessage ID: " + message.getMessageId());

        int actionChoice = getMessageAction();
        String result    = message.sentMessage(actionChoice);
        System.out.println("\n" + result);

        switch (actionChoice) {
            case 1 -> {
                sentMessages.add(message);
                System.out.println("\n--- Message Details ---");
                System.out.println(message.printMessage());
            }
            case 3 -> {
                storedMessages.add(message);
                message.storeMessage();
            }
            default -> System.out.println("Message discarded.");
        }
    }

    private static void displayRecentMessages(List<Message> sentMessages) {
        if (sentMessages.isEmpty()) {
            System.out.println("\nNo messages sent yet.");
            return;
        }
        System.out.println("\n--- Recently Sent (" + sentMessages.size() + ") ---");
        System.out.println("─".repeat(50));
        for (int i = 0; i < sentMessages.size(); i++) {
            Message m = sentMessages.get(i);
            System.out.printf(" %d. ID: %s | To: %s | Hash: %s%n",
                    i + 1, m.getMessageId(), m.getRecipient(), m.getMessageHash());
        }
    }

    private static void displayChatSummary(List<Message> sentMessages,
                                           List<Message> storedMessages) {
        System.out.println("\n" + BORDER);
        System.out.println("           SESSION SUMMARY");
        System.out.println(BORDER);
        System.out.println(" Messages sent this session : " + sentMessages.size());
        System.out.println(" Messages stored for later  : " + storedMessages.size());
        System.out.println(" Total messages sent overall: " + Message.returnTotalMessages());

        if (!sentMessages.isEmpty()) {
            System.out.println("\n--- Message Log ---");
            System.out.println(Message.printMessages(sentMessages));
        }

        System.out.println("\nReturning to main menu...\n");
    }

    // ────────────────────────────────────────────────────────────────────────
    // SMALL UTILITY METHODS
    // ────────────────────────────────────────────────────────────────────────

    private static void displaySectionHeader(String title) {
        System.out.println("\n" + BORDER.substring(0, 40));
        System.out.println("    " + title);
        System.out.println(BORDER.substring(0, 40));
    }

    private static String getNonEmptyInput(String prompt) {
        String input;
        do {
            System.out.print(prompt);
            input = scanner.nextLine().trim();
            if (input.isEmpty()) System.out.println("❌ This field cannot be empty.");
        } while (input.isEmpty());
        return input;
    }

    private static String getInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("❌ Enter a number: ");
            }
        }
    }

    private static int getPositiveIntInput(String prompt) {
        int value;
        do {
            System.out.print(prompt);
            value = getIntInput();
            if (value <= 0) System.out.println("❌ Please enter a positive number.");
        } while (value <= 0);
        return value;
    }

    private static int getMessageAction() {
        System.out.println("\nChoose an action:");
        System.out.println("   1  Send Message");
        System.out.println("   2  Discard Message");
        System.out.println("   3  Store Message (save for later)");
        System.out.print(">> Your choice: ");
        return getIntInput();
    }

    private static String getCurrentTimestamp() {
        return LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // ────────────────────────────────────────────────────────────────────────
    // INNER CLASS: Login
    // ────────────────────────────────────────────────────────────────────────

    public static class Login {

        private final User[] users = new User[MAX_USERS];
        private int userCount = 0;

        public boolean checkUserName(String username) {
            if (username == null || username.isEmpty()) return false;
            return username.contains("_") && username.length() <= 5;
        }

        public boolean checkPasswordComplexity(String password) {
            if (password == null || password.length() < 8) return false;

            boolean hasCapital = false;
            boolean hasNumber  = false;
            boolean hasSpecial = false;

            for (char c : password.toCharArray()) {
                if      (Character.isUpperCase(c))      hasCapital = true;
                else if (Character.isDigit(c))          hasNumber  = true;
                else if (!Character.isLetterOrDigit(c)) hasSpecial = true;
            }
            return hasCapital && hasNumber && hasSpecial;
        }

        public boolean checkCellPhoneNumber(String phone) {
            if (phone == null || phone.isEmpty()) return false;
            return phone.matches("^\\+27[0-9]{9,10}$");
        }

        public String registerUser(String firstName, String lastName,
                                   String username, String password, String phone) {
            if (!checkUserName(username))
                return "Username is not correctly formatted; please ensure that your username "
                        + "contains an underscore and is no more than five characters in length.";

            if (!checkPasswordComplexity(password))
                return "Password is not correctly formatted; please ensure that the password "
                        + "contains at least eight characters, a capital letter, a number, "
                        + "and a special character.";

            if (!checkCellPhoneNumber(phone))
                return "Cell phone number incorrectly formatted or does not contain international code.";

            if (isUsernameTaken(username))
                return "Username already taken. Please choose another.";

            users[userCount++] = new User(firstName, lastName, username, password, phone);
            return "Registration successful! You can now log in.";
        }

        public boolean loginUser(String username, String password) {
            return findUser(username, password) != null;
        }

        public String returnLoginStatus(String username, String password) {
            User user = findUser(username, password);
            if (user != null)
                return "Welcome " + user.firstName + ", " + user.lastName
                        + " it is great to see you again.";
            return "Username or password incorrect, please try again.";
        }

        public User getUser(String username) {
            for (int i = 0; i < userCount; i++)
                if (users[i].username.equals(username)) return users[i];
            return null;
        }

        private boolean isUsernameTaken(String username) {
            for (int i = 0; i < userCount; i++)
                if (users[i].username.equals(username)) return true;
            return false;
        }

        private User findUser(String username, String password) {
            for (int i = 0; i < userCount; i++)
                if (users[i].username.equals(username)
                        && users[i].password.equals(password)) return users[i];
            return null;
        }
    }

    // ────────────────────────────────────────────────────────────────────────
    // INNER CLASS: User
    // ────────────────────────────────────────────────────────────────────────

    public static class User {
        public final String firstName;
        public final String lastName;
        public final String username;
        public final String password;
        public final String phoneNumber;

        public User(String firstName, String lastName,
                    String username, String password, String phoneNumber) {
            this.firstName   = firstName;
            this.lastName    = lastName;
            this.username    = username;
            this.password    = password;
            this.phoneNumber = phoneNumber;
        }
    }
}
