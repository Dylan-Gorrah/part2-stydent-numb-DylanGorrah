package chatapp2;

/**
 * LoginTest — JUnit 4 tests for Part 1 requirements.
 *
 * Covers all 8 test cases specified in the assignment:
 *   ✅ Valid username
 *   ❌ Invalid username
 *   ✅ Valid password
 *   ❌ Invalid password
 *   ✅ Valid SA cell number
 *   ❌ Invalid cell number
 *   ✅ Correct login credentials
 *   ❌ Wrong login credentials
 */

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginTest {

    private ChatApp.Login login;

    @Before
    public void setUp() {
        login = new ChatApp.Login();
    }

    // ── checkUserName() ──────────────────────────────────────────────────────

    @Test
    public void testCheckUserName_validUsername_returnsTrue() {
        assertTrue(login.checkUserName("kyl_1"));
    }

    @Test
    public void testCheckUserName_invalidUsername_returnsFalse() {
        assertFalse(login.checkUserName("kyle!!!!!!!"));
    }

    // ── checkPasswordComplexity() ────────────────────────────────────────────

    @Test
    public void testCheckPasswordComplexity_strongPassword_returnsTrue() {
        assertTrue(login.checkPasswordComplexity("Ch&sec@ke99!"));
    }

    @Test
    public void testCheckPasswordComplexity_weakPassword_returnsFalse() {
        assertFalse(login.checkPasswordComplexity("password"));
    }

    // ── checkCellPhoneNumber() ───────────────────────────────────────────────

    @Test
    public void testCheckCellPhoneNumber_validNumber_returnsTrue() {
        assertTrue(login.checkCellPhoneNumber("+27838968976"));
    }

    @Test
    public void testCheckCellPhoneNumber_noInternationalCode_returnsFalse() {
        assertFalse(login.checkCellPhoneNumber("08966553"));
    }

    // ── loginUser() & returnLoginStatus() ────────────────────────────────────

    @Test
    public void testLoginUser_correctCredentials_returnsTrue() {
        login.registerUser("Kyle", "Smith", "kyl_1", "Ch&sec@ke99!", "+27838968976");

        boolean result = login.loginUser("kyl_1", "Ch&sec@ke99!");
        assertTrue("loginUser() should return true for correct credentials", result);
    }

    @Test
    public void testLoginUser_wrongCredentials_returnsFalse() {
        login.registerUser("Kyle", "Smith", "kyl_1", "Ch&sec@ke99!", "+27838968976");

        boolean result = login.loginUser("kyl_1", "wrongpassword");
        assertFalse("loginUser() should return false for wrong credentials", result);
    }

    @Test
    public void testReturnLoginStatus_correctCredentials_returnsWelcomeMessage() {
        login.registerUser("Kyle", "Smith", "kyl_1", "Ch&sec@ke99!", "+27838968976");

        String status = login.returnLoginStatus("kyl_1", "Ch&sec@ke99!");
        assertEquals("Welcome Kyle, Smith it is great to see you again.", status);
    }

    @Test
    public void testReturnLoginStatus_wrongCredentials_returnsErrorMessage() {
        login.registerUser("Kyle", "Smith", "kyl_1", "Ch&sec@ke99!", "+27838968976");

        String status = login.returnLoginStatus("kyl_1", "wrongpassword");
        assertEquals("Username or password incorrect, please try again.", status);
    }

    // ── registerUser() ───────────────────────────────────────────────────────

    @Test
    public void testRegisterUser_validDetails_returnsSuccessMessage() {
        String result = login.registerUser("Kyle", "Smith", "kyl_1", "Ch&sec@ke99!", "+27838968976");
        assertTrue("Expected success message", result.contains("successful"));
    }

    @Test
    public void testRegisterUser_badUsername_returnsUsernameError() {
        String result = login.registerUser("Kyle", "Smith", "toolongname", "Ch&sec@ke99!", "+27838968976");
        assertTrue("Expected username error", result.contains("Username is not correctly formatted"));
    }

    @Test
    public void testRegisterUser_badPassword_returnsPasswordError() {
        String result = login.registerUser("Kyle", "Smith", "kyl_1", "badpass", "+27838968976");
        assertTrue("Expected password error", result.contains("Password is not correctly formatted"));
    }
}
