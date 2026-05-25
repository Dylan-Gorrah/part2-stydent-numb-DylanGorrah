# ChatApp — Developer Setup Guide

Hand this folder to your developer along with this file.
Everything the developer needs to know is below.

---

## What's in this folder

```
ChatApp/
├── pom.xml                                         ← Maven config (JUnit 4, Java 11)
├── SETUP.md                                        ← this file
└── src/
    ├── main/
    │   └── java/
    │       └── chatapp/
    │           ├── ChatApp.java                    ← main app + Login class + User class
    │           ├── Message.java                    ← all Part 2 message logic
    │           └── MessageStorage.java             ← writes messages to JSON file
    └── test/
        └── java/
            └── chatapp/
                ├── LoginTest.java                  ← JUnit 4 tests for Part 1
                └── MessageTest.java                ← JUnit 4 tests for Part 2
```

---

## Step 1 — Create the NetBeans project

1. Open NetBeans
2. **File → New Project**
3. Choose **Java with Maven → Java Application**
4. Set **Project Name** to `ChatApp`
5. Set **Group Id** to `chatapp`
6. Click **Finish**

NetBeans will create an empty Maven project with the right folder structure.

---

## Step 2 — Replace the generated files

NetBeans creates placeholder files. Replace/add them with the files from this folder:

| File from this folder | Where it goes in NetBeans |
|---|---|
| `pom.xml` | Root of the project — **overwrite** the one NetBeans made |
| `src/main/java/chatapp/ChatApp.java` | `src/main/java/chatapp/` — **overwrite or add** |
| `src/main/java/chatapp/Message.java` | `src/main/java/chatapp/` — **add new file** |
| `src/main/java/chatapp/MessageStorage.java` | `src/main/java/chatapp/` — **add new file** |
| `src/test/java/chatapp/LoginTest.java` | `src/test/java/chatapp/` — **add new file** |
| `src/test/java/chatapp/MessageTest.java` | `src/test/java/chatapp/` — **add new file** |

> **Tip:** In NetBeans you can right-click the `chatapp` package and choose
> **New → Java Class**, type the class name, then paste in the file contents.
> Or just copy the `.java` files directly into the folder using your OS file explorer
> and refresh the project (right-click project → Reload).

---

## Step 3 — Let Maven download JUnit

After replacing `pom.xml`, right-click the project in NetBeans and choose
**Clean and Build** (or run `mvn clean install` in the terminal).

Maven will automatically download JUnit 4 from the internet.
You only need internet access for this first build — after that it's cached locally.

---

## Step 4 — Run the tests

**In NetBeans:**
Right-click the project → **Test** (or press Alt+F6)

**In terminal (from the ChatApp/ folder):**
```
mvn test
```

You should see output ending in something like:
```
Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## Step 5 — Run the app

**In NetBeans:**
Right-click `ChatApp.java` → **Run File**

**In terminal:**
```
mvn package
java -jar target/ChatApp-2.0.jar
```

---

## File responsibilities — quick summary

| File | What it does |
|---|---|
| `ChatApp.java` | Main method, menus, Login inner class, User inner class |
| `Message.java` | All 7 Part 2 methods: checkMessageID, checkRecipientCell, createMessageHash, sentMessage, printMessages, returnTotalMessages, storeMessage |
| `MessageStorage.java` | Writes a message to `messages.json` using FileWriter (the research task) |
| `LoginTest.java` | JUnit 4 — 11 tests covering all 6 Part 1 Login methods |
| `MessageTest.java` | JUnit 4 — 14 tests covering all Part 2 Message methods |

---

## Where does messages.json get saved?

When a user stores a message, `messages.json` is created in whichever folder
the app is **run from**. In NetBeans that's usually the project root (`ChatApp/`).
Each stored message is one line of JSON, for example:

```json
{"messageID":"1234567890","messageNumber":1,"recipient":"+27831234567","message":"Hi there","hash":"12:1:HITHERE","timestamp":"2026-01-01T10:00:00"}
```

---

## GitHub / Maven CI

To have Maven run tests automatically on every push, add a GitHub Actions workflow file at:
`.github/workflows/maven.yml`

Basic content:
```yaml
name: Java CI
on: [push, pull_request]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '11'
          distribution: 'temurin'
      - run: mvn test
```

---

*That's it — the developer should be good to go.*
