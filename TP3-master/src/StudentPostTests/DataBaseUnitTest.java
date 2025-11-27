package StudentPostTests;

import static org.junit.jupiter.api.Assertions.*;

import entityClasses.User;
import org.junit.jupiter.api.*;
import database.Database;
import java.sql.SQLException;

/**
 * <p> Title: DatabaseUnitTest Class. </p>
 * 
 * <p> Description: JUnit test class for testing CRUD operations on User management 
 * in the Database class. Uses H2 in-memory database with reset capability for clean 
 * test isolation. </p>
 * 
 */
public class DataBaseUnitTest {

    private Database db;
    private User testUser;

    /**
     * <p> Method: setup </p>
     * 
     * <p> Description: Initializes database connection and creates a clean test state 
     * before each test. </p>
     * 
     * @throws SQLException when database connection cannot be established
     */
    @BeforeEach
    void setup() throws SQLException {
        db = new Database();
        db.connectToDatabase();
        db.resetDatabase();
        testUser = new User(
                "vishnu01", "SecurePass123", "Vishnu", "Devireddy", "Student", "Vish",
                "vishnu01@test.com", true, false, false
        );
    }

    /**
     * <p> Method: teardown </p>
     * 
     * <p> Description: Closes database connection after each test completes. </p>
     */
    @AfterEach
    void teardown() {
        db.closeConnection();
    }

    /**
     * <p> Method: testRegisterAndExistence </p>
     * 
     * <p> Description: Verifies that a user can be registered and subsequently 
     * checked for existence in the database. </p>
     */
    @Test
    void testRegisterAndExistence() throws SQLException {
        db.register(testUser);
        assertTrue(db.doesUserExist(testUser.getUserName()));
        assertEquals(1, db.getNumberOfUsers());
    }

    /**
     * <p> Method: testUpdateUserInfo </p>
     * 
     * <p> Description: Updates first, middle, and last names and verifies changes 
     * are persisted correctly. </p>
     */
    @Test
    void testUpdateUserInfo() throws SQLException {
        db.register(testUser);
        
        db.updateFirstName(testUser.getUserName(), "Akash");
        db.updateMiddleName(testUser.getUserName(), "Reddy");
        db.updateLastName(testUser.getUserName(), "Tutor");
        
        assertEquals("Akash", db.getFirstName(testUser.getUserName()));
        assertEquals("Reddy", db.getMiddleName(testUser.getUserName()));
        assertEquals("Tutor", db.getLastName(testUser.getUserName()));
    }

    /**
     * <p> Method: testUpdateEmailAndPassword </p>
     * 
     * <p> Description: Updates email and password fields and confirms the changes 
     * are saved properly. </p>
     */
    @Test
    void testUpdateEmailAndPassword() throws SQLException {
        db.register(testUser);
        
        db.updateEmailAddress(testUser.getUserName(), "vishnu02@test.com");
        assertEquals("vishnu02@test.com", db.getEmailAddress(testUser.getUserName()));
        
        assertTrue(db.updatePassword(testUser.getUserName(), "NewSecure456"));
    }

    /**
     * <p> Method: testRoleUpdates </p>
     * 
     * <p> Description: Toggles admin, student, and staff roles and verifies each 
     * role change is persisted correctly. </p>
     */
    @Test
    void testRoleUpdates() throws SQLException {
        db.register(testUser);
        
        assertTrue(db.updateUserRole(testUser.getUserName(), "Admin", "false"));
        assertTrue(db.updateUserRole(testUser.getUserName(), "Student", "true"));
        assertTrue(db.updateUserRole(testUser.getUserName(), "Staff", "true"));
        
        db.getUserAccountDetails(testUser.getUserName());
        assertFalse(db.getCurrentAdminRole());
        assertTrue(db.getCurrentNewRole1());
        assertTrue(db.getCurrentNewRole2());
    }

    /**
     * <p> Method: testDeleteUser </p>
     * 
     * <p> Description: Deletes a user and verifies the user is removed from 
     * the database. </p>
     */
    @Test
    void testDeleteUser() throws SQLException {
        db.register(testUser);
        assertTrue(db.deleteUser(testUser.getUserName()));
        assertFalse(db.doesUserExist(testUser.getUserName()));
        assertEquals(0, db.getNumberOfUsers());
    }

    /**
     * <p> Method: testDuplicateUserRegistration </p>
     * 
     * <p> Description: Attempts to register a duplicate username and verifies 
     * that an SQLException is thrown as expected. </p>
     * 
     * @throws SQLException when duplicate username is attempted
     */
    @Test
    void testDuplicateUserRegistration() throws SQLException {
        db.register(testUser);
        User duplicateUser = new User(
                "vishnu01", "DifferentPass789", "Demi", "Ann", "Student", "Demi",
                "demi01@test.com", false, true, false
        );
        
        assertThrows(SQLException.class, () -> {
            db.register(duplicateUser);
        });
    }

    /**
     * <p> Method: testInvalidUserDeletion </p>
     * 
     * <p> Description: Attempts to delete a non-existing user and verifies 
     * the operation returns false. </p>
     */
    @Test
    void testInvalidUserDeletion() {
        assertFalse(db.deleteUser("nonexistentuser"));
        assertEquals(0, db.getNumberOfUsers());
    }
}
