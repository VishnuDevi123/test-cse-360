package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.security.SecureRandom;

import entityClasses.User;
import entityClasses.PostList;
import entityClasses.Reply;

import entityClasses.Request;
import entityClasses.RequestList;
import entityClasses.RubricItem;

public class Database {

    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()-_=+[]{};:,.<>?";
    private static final String ALL_CHARS = UPPER + LOWER + DIGITS + SPECIAL;
    private static final SecureRandom random = new SecureRandom();

    static final String JDBC_DRIVER = "org.h2.Driver";
    static final String DB_URL = "jdbc:h2:~/FoundationDatabase";

    static final String USER = "sa";
    static final String PASS = "";

    private Connection connection = null;
    private Statement statement = null;

    private String currentUsername;
    private String currentPassword;
    private String currentFirstName;
    private String currentMiddleName;
    private String currentLastName;
    private String currentPreferredFirstName;
    private String currentEmailAddress;
    private boolean currentAdminRole;
    private boolean currentNewRole1;
    private boolean currentNewRole2;

    public entityClasses.RequestList requestList = new entityClasses.RequestList();
    private int nextRequestID = 1;

    public Database() {}

    public void connectToDatabase() throws SQLException {
        try {
            Class.forName(JDBC_DRIVER);
            connection = DriverManager.getConnection(DB_URL, USER, PASS);
            statement = connection.createStatement();
            createTables();

            // load persisted requests and initialize request ID counter
            loadRequestsFromDatabase();
            initializeRequestIDFromDatabase();

        } catch (ClassNotFoundException e) {
            System.err.println("JDBC Driver not found: " + e.getMessage());
        }
    }

    private void createTables() throws SQLException {
        String userTable = "CREATE TABLE IF NOT EXISTS userDB ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "userName VARCHAR(255) UNIQUE, "
                + "password VARCHAR(255), "
                + "firstName VARCHAR(255), "
                + "middleName VARCHAR(255), "
                + "lastName VARCHAR(255), "
                + "preferredFirstName VARCHAR(255), "
                + "emailAddress VARCHAR(255), "
                + "adminRole BOOL DEFAULT FALSE, "
                + "newRole1 BOOL DEFAULT FALSE, "
                + "newRole2 BOOL DEFAULT FALSE)";
        statement.execute(userTable);

        String invitationCodesTable = "CREATE TABLE IF NOT EXISTS InvitationCodes ("
                + "code VARCHAR(10) PRIMARY KEY, "
                + "emailAddress VARCHAR(255), "
                + "role VARCHAR(10), "
                + "expiresAt TIMESTAMP)";
        statement.execute(invitationCodesTable);

        String OTP = "CREATE TABLE IF NOT EXISTS OTP ("
                + "code VARCHAR(14) PRIMARY KEY, "
                + "userName VARCHAR(255))";
        statement.execute(OTP);

        String postTable = "CREATE TABLE IF NOT EXISTS posts ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "authorName VARCHAR(255), "
                + "threadName VARCHAR(255), "
                + "title VARCHAR(255), "
                + "content CLOB, "
                + "deleted BOOL DEFAULT FALSE)";
        statement.execute(postTable);

        String replyTable = "CREATE TABLE IF NOT EXISTS replies ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "parentPostId INT, "
                + "authorUsername VARCHAR(255), "
                + "content CLOB, "
                + "Read BOOL DEFAULT FALSE)";
        statement.execute(replyTable);

        // table for staff/admin requests (persistent)
        String requestTable = "CREATE TABLE IF NOT EXISTS requests ("
                + "id INT PRIMARY KEY, "
                + "staffUserName VARCHAR(255), "
                + "description CLOB, "
                + "adminNotes CLOB, "
                + "status VARCHAR(20), "
                + "originalRequestID INT)";
        statement.execute(requestTable);

        // NEW: table to store full history of each request
        String requestHistoryTable = "CREATE TABLE IF NOT EXISTS request_history ("
                + "history_id INT AUTO_INCREMENT PRIMARY KEY, "
                + "request_id INT, "
                + "version INT, "
                + "description CLOB, "
                + "adminNotes CLOB, "
                + "status VARCHAR(20), "
                + "changedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP(), "
                + "FOREIGN KEY (request_id) REFERENCES requests(id))";
        statement.execute(requestHistoryTable);
        
        String threadTable = "CREATE TABLE IF NOT EXISTS threads ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "name VARCHAR(255) UNIQUE, "
                + "deleted BOOL DEFAULT FALSE)";
        statement.execute(threadTable);
        
        String rubricTable = "CREATE TABLE IF NOT EXISTS rubricItems ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "description VARCHAR(255), "
                + "maxScore INT, "
                + "weight DOUBLE)";
        statement.execute(rubricTable);
    }

    public boolean isDatabaseEmpty() {
        String query = "SELECT COUNT(*) AS count FROM userDB";
        try {
            ResultSet resultSet = statement.executeQuery(query);
            if (resultSet.next()) return resultSet.getInt("count") == 0;
        } catch (SQLException e) { return false; }
        return true;
    }

    public int getNumberOfUsers() {
        String query = "SELECT COUNT(*) AS count FROM userDB";
        try {
            ResultSet resultSet = statement.executeQuery(query);
            if (resultSet.next()) return resultSet.getInt("count");
        } catch (SQLException e) { return 0; }
        return 0;
    }

    public void register(User user) throws SQLException {
        String insertUser = "INSERT INTO userDB (userName, password, firstName, middleName, "
                + "lastName, preferredFirstName, emailAddress, adminRole, newRole1, newRole2) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(insertUser)) {
            currentUsername = user.getUserName();
            pstmt.setString(1, currentUsername);

            currentPassword = user.getPassword();
            pstmt.setString(2, currentPassword);

            currentFirstName = user.getFirstName();
            pstmt.setString(3, currentFirstName);

            currentMiddleName = user.getMiddleName();
            pstmt.setString(4, currentMiddleName);

            currentLastName = user.getLastName();
            pstmt.setString(5, currentLastName);

            currentPreferredFirstName = user.getPreferredFirstName();
            pstmt.setString(6, currentPreferredFirstName);

            currentEmailAddress = user.getEmailAddress();
            pstmt.setString(7, currentEmailAddress);

            currentAdminRole = user.getAdminRole();
            pstmt.setBoolean(8, currentAdminRole);

            currentNewRole1 = user.getNewRole1();
            pstmt.setBoolean(9, currentNewRole1);

            currentNewRole2 = user.getNewRole2();
            pstmt.setBoolean(10, currentNewRole2);

            pstmt.executeUpdate();
        }
    }

    public List<String> getUserList() {
        List<String> userList = new ArrayList<>();
        userList.add("<Select a User>");
        String query = "SELECT userName FROM userDB";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) userList.add(rs.getString("userName"));
        } catch (SQLException e) { return null; }
        return userList;
    }

    public boolean loginAdmin(User user) {
        String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND adminRole = TRUE";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, user.getUserName());
            pstmt.setString(2, user.getPassword());
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean loginRole1(User user) {
        String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND newRole1 = TRUE";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, user.getUserName());
            pstmt.setString(2, user.getPassword());
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean loginRole2(User user) {
        String query = "SELECT * FROM userDB WHERE userName = ? AND password = ? AND newRole2 = TRUE";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, user.getUserName());
            pstmt.setString(2, user.getPassword());
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean doesUserExist(String userName) {
        String query = "SELECT COUNT(*) FROM userDB WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, userName);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public int getNumberOfRoles(User user) {
        int numberOfRoles = 0;
        if (user.getAdminRole()) numberOfRoles++;
        if (user.getNewRole1()) numberOfRoles++;
        if (user.getNewRole2()) numberOfRoles++;
        return numberOfRoles;
    }

    public String generateOTPCode(String userName) {
        StringBuilder otp = new StringBuilder(12);
        otp.append(UPPER.charAt(random.nextInt(UPPER.length())));
        otp.append(LOWER.charAt(random.nextInt(LOWER.length())));
        otp.append(DIGITS.charAt(random.nextInt(DIGITS.length())));
        otp.append(SPECIAL.charAt(random.nextInt(SPECIAL.length())));
        for (int i = 4; i < 12; i++)
            otp.append(ALL_CHARS.charAt(random.nextInt(ALL_CHARS.length())));

        String OTP = otp.toString();
        String query = "INSERT INTO OTP (code, userName) VALUES (?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, OTP);
            pstmt.setString(2, userName);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }

        return OTP;
    }

    public String getOtpForUser(String userName) {
        String query = "SELECT code FROM OTP WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, userName);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("code");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void removeOTPAfterUse(String code) {
        String query = "DELETE FROM OTP WHERE code = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, code);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public String generateInvitationCode(String emailAddress, String role) {
        String code = UUID.randomUUID().toString().substring(0, 6);
        String sql  = "INSERT INTO InvitationCodes (code, emailAddress, role, expiresAt) VALUES (?, ?, ?, ?)";
        java.sql.Timestamp expires =
                java.sql.Timestamp.from(java.time.Instant.now().plus(15, java.time.temporal.ChronoUnit.MINUTES));

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, code);
            pstmt.setString(2, emailAddress);
            pstmt.setString(3, role);
            pstmt.setTimestamp(4, expires);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }

        return code;
    }

    public int getNumberOfInvitations() {
        String query = "SELECT COUNT(*) AS count FROM InvitationCodes "
                + "WHERE expiresAt IS NOT NULL AND expiresAt >= CURRENT_TIMESTAMP()";
        try {
            ResultSet resultSet = statement.executeQuery(query);
            if (resultSet.next()) return resultSet.getInt("count");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public boolean emailaddressHasBeenUsed(String emailAddress) {
        String query = "SELECT COUNT(*) AS count FROM InvitationCodes "
                + "WHERE emailAddress = ? "
                + "AND expiresAt IS NOT NULL AND expiresAt >= CURRENT_TIMESTAMP()";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, emailAddress);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("count") > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public String getRoleGivenAnInvitationCode(String code) {
        String query = "SELECT role FROM InvitationCodes WHERE code = ? "
                + "AND expiresAt IS NOT NULL AND expiresAt >= CURRENT_TIMESTAMP()";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, code);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("role");
        } catch (SQLException e) { e.printStackTrace(); }
        return "";
    }

    public String getEmailAddressUsingCode (String code ) {
        String query = "SELECT emailAddress FROM InvitationCodes WHERE code = ? "
                + "AND expiresAt IS NOT NULL AND expiresAt >= CURRENT_TIMESTAMP()";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, code);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("emailAddress");
        } catch (SQLException e) { e.printStackTrace(); }
        return "";
    }

    public void removeInvitationAfterUse(String code) {
        String query = "SELECT COUNT(*) AS count FROM InvitationCodes WHERE code = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, code);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                query = "DELETE FROM InvitationCodes WHERE code = ?";
                try (PreparedStatement pstmt2 = connection.prepareStatement(query)) {
                    pstmt2.setString(1, code);
                    pstmt2.executeUpdate();
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public String getFirstName(String username) {
        String query = "SELECT firstName FROM userDB WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("firstName");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void updateFirstName(String username, String firstName) {
        String query = "UPDATE userDB SET firstName = ? WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, firstName);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
            currentFirstName = firstName;
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public String getMiddleName(String username) {
        String query = "SELECT MiddleName FROM userDB WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("middleName");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void updateMiddleName(String username, String middleName) {
        String query = "UPDATE userDB SET middleName = ? WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, middleName);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
            currentMiddleName = middleName;
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public String getLastName(String username) {
        String query = "SELECT LastName FROM userDB WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("lastName");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void updateLastName(String username, String lastName) {
        String query = "UPDATE userDB SET lastName = ? WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, lastName);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
            currentLastName = lastName;
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public String getPreferredFirstName(String username) {
        String query = "SELECT preferredFirstName FROM userDB WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("firstName");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void updatePreferredFirstName(String username, String preferredFirstName) {
        String query = "UPDATE userDB SET preferredFirstName = ? WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, preferredFirstName);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
            currentPreferredFirstName = preferredFirstName;
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public String getEmailAddress(String username) {
        String query = "SELECT emailAddress FROM userDB WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("emailAddress");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void updateEmailAddress(String username, String emailAddress) {
        String query = "UPDATE userDB SET emailAddress = ? WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, emailAddress);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
            currentEmailAddress = emailAddress;
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean updatePassword(String username, String newPassword) {
        String query = "UPDATE userDB SET password = ? WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, newPassword);
            pstmt.setString(2, username);
            int rows = pstmt.executeUpdate();
            if (rows == 0) return false;
            if (currentUsername != null && currentUsername.equals(username))
                currentPassword = newPassword;
            return true;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean getUserAccountDetails(String username) {
        String query = "SELECT * FROM userDB WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            rs.next();
            currentUsername = rs.getString(2);
            currentPassword = rs.getString(3);
            currentFirstName = rs.getString(4);
            currentMiddleName = rs.getString(5);
            currentLastName = rs.getString(6);
            currentPreferredFirstName = rs.getString(7);
            currentEmailAddress = rs.getString(8);
            currentAdminRole = rs.getBoolean(9);
            currentNewRole1 = rs.getBoolean(10);
            currentNewRole2 = rs.getBoolean(11);
            return true;
        } catch (SQLException e) { return false; }
    }

    public boolean updateUserRole(String username, String role, String value) {
        if (role.compareTo("Admin") == 0) {
            String query = "UPDATE userDB SET adminRole = ? WHERE username = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(query)) {
                pstmt.setString(1, value);
                pstmt.setString(2, username);
                pstmt.executeUpdate();
                currentAdminRole = value.compareTo("true") == 0;
                return true;
            } catch (SQLException e) { return false; }
        }

        if (role.compareTo("Student") == 0) {
            String query = "UPDATE userDB SET newRole1 = ? WHERE username = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(query)) {
                pstmt.setString(1, value);
                pstmt.setString(2, username);
                pstmt.executeUpdate();
                currentNewRole1 = value.compareTo("true") == 0;
                return true;
            } catch (SQLException e) { return false; }
        }

        if (role.compareTo("Staff") == 0) {
            String query = "UPDATE userDB SET newRole2 = ? WHERE username = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(query)) {
                pstmt.setString(1, value);
                pstmt.setString(2, username);
                pstmt.executeUpdate();
                currentNewRole2 = value.compareTo("true") == 0;
                return true;
            } catch (SQLException e) { return false; }
        }

        return false;
    }

    public String getCurrentUsername() { return currentUsername; }
    public String getCurrentPassword() { return currentPassword; }
    public String getCurrentFirstName() { return currentFirstName; }
    public String getCurrentMiddleName() { return currentMiddleName; }
    public String getCurrentLastName() { return currentLastName; }
    public String getCurrentPreferredFirstName() { return currentPreferredFirstName; }
    public String getCurrentEmailAddress() { return currentEmailAddress; }
    public boolean getCurrentAdminRole() { return currentAdminRole; }
    public boolean getCurrentNewRole1() { return currentNewRole1; }
    public boolean getCurrentNewRole2() { return currentNewRole2; }

    public void dump() throws SQLException {
        String query = "SELECT * FROM userDB";
        ResultSet resultSet = statement.executeQuery(query);
        ResultSetMetaData meta = resultSet.getMetaData();
        while (resultSet.next()) {
            for (int i = 0; i < meta.getColumnCount(); i++) {
                System.out.println(meta.getColumnLabel(i + 1) + ": " +
                        resultSet.getString(i + 1));
            }
            System.out.println();
        }
        resultSet.close();
    }

    public void closeConnection() {
        try { if(statement!=null) statement.close(); } catch(SQLException se2) { se2.printStackTrace(); }
        try { if(connection!=null) connection.close(); } catch(SQLException se){ se.printStackTrace(); }
    }

    public void resetDatabase() {
        try {
            statement.execute("DROP ALL OBJECTS");
            System.out.println("Database has been reset.");
            createTables();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public int getNumberOfAdmins() {
        String query = "SELECT COUNT(*) AS count FROM userDB WHERE adminRole = TRUE";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("count");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public boolean isAdmin(String username) {
        String query = "SELECT adminRole FROM userDB WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getBoolean("adminRole");
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean deleteUser(String username) {
        String query = "DELETE FROM userDB WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, username);
            int rows = pstmt.executeUpdate();
            if (rows > 0 && currentUsername != null && currentUsername.equals(username)) {
                currentUsername = null;
                currentPassword = null;
                currentFirstName = null;
                currentMiddleName = null;
                currentLastName = null;
                currentPreferredFirstName = null;
                currentEmailAddress = null;
                currentAdminRole = false;
                currentNewRole1 = false;
                currentNewRole2 = false;
            }
            return rows > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public java.util.List<User> getAllUsersDetailed() {
        java.util.List<User> users = new java.util.ArrayList<>();
        String sql = "SELECT userName, password, firstName, middleName, lastName, "
                + "preferredFirstName, emailAddress, adminRole, newRole1, newRole2 "
                + "FROM userDB ORDER BY userName";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User u = new User(
                        rs.getString("userName"),
                        rs.getString("password"),
                        rs.getString("firstName"),
                        rs.getString("middleName"),
                        rs.getString("lastName"),
                        rs.getString("preferredFirstName"),
                        rs.getString("emailAddress"),
                        rs.getBoolean("adminRole"),
                        rs.getBoolean("newRole1"),
                        rs.getBoolean("newRole2")
                );
                users.add(u);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return users;
    }

    public int getAdminCount() {
        String query = "SELECT COUNT(*) AS cnt FROM userDB WHERE adminRole = TRUE";
        try (Statement st = connection.createStatement()) {
            ResultSet rs = st.executeQuery(query);
            if (rs.next()) return rs.getInt("cnt");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    /** Return the in-memory request list storage */
    public RequestList getRequestList() {
        return requestList;
    }

    /** Generate a unique ID for each request */
    public int getNextRequestID() {
        return nextRequestID++;
    }

    /** Insert a new request into the in-memory list and persist it in the database */
    public void insertRequest(Request r) {
        requestList.addRequest(r);

        String sql = "INSERT INTO requests (id, staffUserName, description, adminNotes, status, originalRequestID) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, r.getRequestID());
            ps.setString(2, r.getStaffUserName());
            ps.setString(3, r.getDescription());
            ps.setString(4, r.getAdminNotes());
            ps.setString(5, r.getStatus());
            if (r.getOriginalRequestID() == null) {
                ps.setNull(6, java.sql.Types.INTEGER);
            } else {
                ps.setInt(6, r.getOriginalRequestID());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // NEW: history entry for the initial creation
        addRequestHistoryRow(r.getRequestID(), r.getDescription(), r.getAdminNotes(), r.getStatus());
    }

    /** Close a request and persist the change */
    public void closeRequestInDB(int id, String adminNotes) {
        // Get current description (so history row has the final state)
        String currentDescription = null;
        String selectSql = "SELECT description FROM requests WHERE id = ?";
        try (PreparedStatement sel = connection.prepareStatement(selectSql)) {
            sel.setInt(1, id);
            ResultSet rs = sel.executeQuery();
            if (rs.next()) {
                currentDescription = rs.getString("description");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sql = "UPDATE requests SET status = ?, adminNotes = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "CLOSED");
            ps.setString(2, adminNotes);
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // NEW: history entry representing the CLOSED state
        addRequestHistoryRow(id, currentDescription, adminNotes, "CLOSED");
    }

    /** Reopen a request and persist the update */
    public void reopenRequestInDB(int id, String newDescription, Integer originalID) {
        // Get current admin notes (status will change, notes stay)
        String currentAdminNotes = null;
        String selectSql = "SELECT adminNotes FROM requests WHERE id = ?";
        try (PreparedStatement sel = connection.prepareStatement(selectSql)) {
            sel.setInt(1, id);
            ResultSet rs = sel.executeQuery();
            if (rs.next()) {
                currentAdminNotes = rs.getString("adminNotes");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sql = "UPDATE requests SET status = ?, description = ?, originalRequestID = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "REOPENED");
            ps.setString(2, newDescription);

            if (originalID == null) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, originalID);
            }

            ps.setInt(4, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // NEW: history entry for REOPENED state
        addRequestHistoryRow(id, newDescription, currentAdminNotes, "REOPENED");
    }

    /** Update request description in DB */
    public void updateRequestDescriptionInDB(int id, String newDescription) {
        // Get current admin notes and status to record full state in history
        String currentAdminNotes = null;
        String currentStatus = null;
        String selectSql = "SELECT adminNotes, status FROM requests WHERE id = ?";
        try (PreparedStatement sel = connection.prepareStatement(selectSql)) {
            sel.setInt(1, id);
            ResultSet rs = sel.executeQuery();
            if (rs.next()) {
                currentAdminNotes = rs.getString("adminNotes");
                currentStatus = rs.getString("status");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sql = "UPDATE requests SET description = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, newDescription);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // NEW: history entry with new description
        addRequestHistoryRow(id, newDescription, currentAdminNotes, currentStatus);
    }

    /** Add admin notes and persist */
    public void updateAdminNotesInDB(int id, String notes) {
        // Get current description and status so the history row has full state
        String currentDescription = null;
        String currentStatus = null;
        String selectSql = "SELECT description, status FROM requests WHERE id = ?";
        try (PreparedStatement sel = connection.prepareStatement(selectSql)) {
            sel.setInt(1, id);
            ResultSet rs = sel.executeQuery();
            if (rs.next()) {
                currentDescription = rs.getString("description");
                currentStatus = rs.getString("status");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sql = "UPDATE requests SET adminNotes = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, notes);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // NEW: history entry with new admin notes
        addRequestHistoryRow(id, currentDescription, notes, currentStatus);
    }

    // ========= NEW: Request history helpers =========

    /**
     * Insert a new row into request_history for a given request state.
     */
    private void addRequestHistoryRow(int requestId, String description, String adminNotes, String status) {
        if (connection == null) return;

        int nextVersion = 1;

        // Find current max version for this request
        String findSql = "SELECT COALESCE(MAX(version), 0) AS max_ver FROM request_history WHERE request_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(findSql)) {
            ps.setInt(1, requestId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nextVersion = rs.getInt("max_ver") + 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Insert new history row
        String insertSql = "INSERT INTO request_history (request_id, version, description, adminNotes, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(insertSql)) {
            ps.setInt(1, requestId);
            ps.setInt(2, nextVersion);
            ps.setString(3, description);
            ps.setString(4, adminNotes);
            ps.setString(5, status);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Get history as a list of formatted lines, in version order.
     * You can use this in ViewOriginalRequest to show full history.
     */
    public java.util.List<String> getRequestHistoryForDisplay(int requestId) {
        java.util.List<String> historyLines = new java.util.ArrayList<>();

        String sql = "SELECT version, status, description, adminNotes, changedAt "
                   + "FROM request_history "
                   + "WHERE request_id = ? "
                   + "ORDER BY version ASC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int version = rs.getInt("version");
                String status = rs.getString("status");
                String desc = rs.getString("description");
                String notes = rs.getString("adminNotes");
                Timestamp ts = rs.getTimestamp("changedAt");

                StringBuilder sb = new StringBuilder();
                sb.append("Version ").append(version)
                  .append("  |  Status: ").append(status);
                if (ts != null) {
                    sb.append("  |  Time: ").append(ts.toString());
                }
                sb.append("\nDescription: ")
                  .append(desc == null ? "" : desc);
                sb.append("\nAdmin Notes: ")
                  .append(notes == null ? "" : notes);

                historyLines.add(sb.toString());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return historyLines;
    }

    // ========= POSTS & REPLIES (unchanged) =========

    public void addPost(String author, String threadName,String title, String content){
        String sql = "INSERT INTO posts (authorName, threadName, title, content) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, author);
            pstmt.setString(2, threadName);
            pstmt.setString(3, title);
            pstmt.setString(4, content);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public ArrayList<PostList.Post> getAllPosts(){
        ArrayList<PostList.Post> posts = new ArrayList<>();
        String sql = "SELECT * FROM posts";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                PostList.Post p = new PostList.Post(
                        rs.getInt("id"),
                        rs.getString("authorName"),
                        rs.getString("threadName"),
                        rs.getString("title"),
                        rs.getString("content")
                );
                p.setDeleted(rs.getBoolean("deleted"));
                posts.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }

        return posts;
    }

    public Boolean deletePost(int id){
        String sql = "UPDATE posts SET deleted = TRUE WHERE id = ?";
        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }catch (SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    public ArrayList<PostList.Post> getUserPost(String name){
        ArrayList<PostList.Post> posts = new ArrayList<>();
        String sql = "SELECT * FROM posts WHERE authorName = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                PostList.Post p = new PostList.Post(
                        rs.getInt("id"),
                        rs.getString("authorName"),
                        rs.getString("threadName"),
                        rs.getString("title"),
                        rs.getString("content")
                );
                p.setDeleted(rs.getBoolean("deleted"));
                posts.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return posts;
    }

    public ArrayList<PostList.Post> getThreadPost(String thread){
        ArrayList<PostList.Post> posts = new ArrayList<>();
        String sql = "SELECT * FROM posts WHERE threadName = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, thread);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                PostList.Post p = new PostList.Post(
                        rs.getInt("id"),
                        rs.getString("authorName"),
                        rs.getString("threadName"),
                        rs.getString("title"),
                        rs.getString("content")
                );
                p.setDeleted(rs.getBoolean("deleted"));
                posts.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return posts;
    }

    public void addReply(int parentPostId, String author, String content){
        String sql = "INSERT INTO replies (parentPostID, authorUsername, content) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, parentPostId);
            pstmt.setString(2, author);
            pstmt.setString(3, content);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public ArrayList<Reply> getAllReplies(){
        ArrayList<Reply> replies = new ArrayList<>();
        String sql = "SELECT * FROM replies";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                Reply r = new Reply(
                        rs.getInt("id"),
                        rs.getInt("parentPostID"),
                        rs.getString("authorUsername"),
                        rs.getString("content")
                );
                r.setRead(rs.getBoolean("Read"));
                replies.add(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }

        return replies;
    }

    public ArrayList<Reply> getRepliesForPost(int postId){
        ArrayList<Reply> replies = new ArrayList<>();
        String sql = "SELECT * FROM replies WHERE parentPostID = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                Reply r = new Reply(
                        rs.getInt("id"),
                        rs.getInt("parentPostID"),
                        rs.getString("authorUsername"),
                        rs.getString("content")
                );
                r.setRead(rs.getBoolean("Read"));
                replies.add(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }

        return replies;
    }

    public Boolean markReplyAsRead(int replyId){
        String sql = "UPDATE replies SET Read = TRUE WHERE id = ?";
        try(PreparedStatement ps = connection.prepareStatement(sql)){
            ps.setInt(1, replyId);
            return ps.executeUpdate() > 0;
        }catch (SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    /** Load all requests from the database into the in-memory RequestList. */
    private void loadRequestsFromDatabase() {
        requestList = new RequestList();

        String sql = "SELECT id, staffUserName, description, adminNotes, status, originalRequestID "
                   + "FROM requests";
        try (Statement st = connection.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                int id = rs.getInt("id");
                String staffUserName = rs.getString("staffUserName");
                String description = rs.getString("description");
                String adminNotes = rs.getString("adminNotes");
                String status = rs.getString("status");
                int origId = rs.getInt("originalRequestID");
                Integer originalID = null;
                if (!rs.wasNull()) {
                    originalID = origId;
                }

                Request r = new Request(id, staffUserName, description, status);
                r.setAdminNotes(adminNotes == null ? "" : adminNotes);
                r.setOriginalRequestID(originalID);

                requestList.addRequest(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Initialize nextRequestID based on the max id currently in the DB. */
    private void initializeRequestIDFromDatabase() {
        String sql = "SELECT MAX(id) AS max_id FROM requests";
        try (Statement st = connection.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            if (rs.next()) {
                int maxId = rs.getInt("max_id");
                if (!rs.wasNull() && maxId >= 1) {
                    nextRequestID = maxId + 1;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public Connection getConnection() {
        return connection;
    }
    
 // ========= THREADS (for Staff/Student discussions) =========

    /**********
     * <p> Method: addThread(String) </p>
     *
     * <p> Description: Insert a new thread row. The name must be unique. </p>
     *
     * @param name the thread name
     * @return true if inserted, false otherwise
     */
    public boolean addThread(String name) {
        if (name == null || name.trim().length() == 0) return false;

        String sql = "INSERT INTO threads (name, deleted) VALUES (?, FALSE)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            // Most likely a unique constraint violation (duplicate name)
            e.printStackTrace();
            return false;
        }
    }

    /**********
     * <p> Method: renameThread(String, String) </p>
     *
     * <p> Description: Rename an existing thread. </p>
     *
     * @param oldName the current thread name
     * @param newName the new thread name
     * @return true if renamed, false otherwise
     */
    public boolean renameThread(String oldName, String newName) {
        if (oldName == null || newName == null || newName.trim().length() == 0) return false;

        String sql = "UPDATE threads SET name = ? WHERE name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, newName.trim());
            ps.setString(2, oldName);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            // Duplicate new name or other DB error
            e.printStackTrace();
            return false;
        }
    }

    /**********
     * <p> Method: markThreadDeleted(String) </p>
     *
     * <p> Description: Soft-delete a thread by setting its deleted flag to TRUE. Posts are
     * not removed and remain visible via Staff-only views. </p>
     *
     * @param name the thread name
     * @return true if updated, false otherwise
     */
    public boolean markThreadDeleted(String name) {
        if (name == null) return false;

        String sql = "UPDATE threads SET deleted = TRUE WHERE name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**********
     * <p> Method: restoreThread(String) </p>
     *
     * <p> Description: Restore a previously soft-deleted thread. </p>
     *
     * @param name the thread name
     * @return true if updated, false otherwise
     */
    public boolean restoreThread(String name) {
        if (name == null) return false;

        String sql = "UPDATE threads SET deleted = FALSE WHERE name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**********
     * <p> Method: getAllActiveThreads() </p>
     *
     * <p> Description: Return all non-deleted thread names sorted alphabetically. </p>
     *
     * @return list of active thread names
     */
    public ArrayList<String> getAllActiveThreads() {
        ArrayList<String> list = new ArrayList<>();
        String sql = "SELECT name FROM threads WHERE deleted = FALSE ORDER BY name";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**********
     * <p> Method: getDeletedThreads() </p>
     *
     * <p> Description: Return all soft-deleted thread names sorted alphabetically. </p>
     *
     * @return list of deleted thread names
     */
    public ArrayList<String> getDeletedThreads() {
        ArrayList<String> list = new ArrayList<>();
        String sql = "SELECT name FROM threads WHERE deleted = TRUE ORDER BY name";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ========= RUBRIC ITEMS (for Staff/Admin evaluation parameters) =========

    /**********
     * <p> Method: addRubricItem(RubricItem) </p>
     *
     * <p> Description: Insert a new rubric item into the database. </p>
     *
     * @param item the rubric item to add
     * @return true if inserted, false otherwise
     */
    public boolean addRubricItem(RubricItem item) {
        if (item == null || item.getDescription() == null || item.getDescription().trim().isEmpty()) {
            return false;
        }

        String sql = "INSERT INTO rubricItems (description, maxScore, weight) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, item.getDescription().trim());
            ps.setInt(2, item.getMaxScore());
            ps.setDouble(3, item.getWeight());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**********
     * <p> Method: getAllRubricItems() </p>
     *
     * <p> Description: Return all rubric items from the database. </p>
     *
     * @return list of all rubric items
     */
    public ArrayList<RubricItem> getAllRubricItems() {
        ArrayList<RubricItem> list = new ArrayList<>();
        String sql = "SELECT id, description, maxScore, weight FROM rubricItems ORDER BY id";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                RubricItem item = new RubricItem(
                    rs.getInt("id"),
                    rs.getString("description"),
                    rs.getInt("maxScore"),
                    rs.getDouble("weight")
                );
                list.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**********
     * <p> Method: updateRubricItem(RubricItem) </p>
     *
     * <p> Description: Update an existing rubric item in the database. </p>
     *
     * @param item the rubric item with updated values
     * @return true if updated, false otherwise
     */
    public boolean updateRubricItem(RubricItem item) {
        if (item == null || item.getId() <= 0 || 
            item.getDescription() == null || item.getDescription().trim().isEmpty()) {
            return false;
        }

        String sql = "UPDATE rubricItems SET description = ?, maxScore = ?, weight = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, item.getDescription().trim());
            ps.setInt(2, item.getMaxScore());
            ps.setDouble(3, item.getWeight());
            ps.setInt(4, item.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**********
     * <p> Method: deleteRubricItem(int id) </p>
     *
     * <p> Description: Delete a rubric item from the database. </p>
     *
     * @param id the id of the rubric item to delete
     * @return true if deleted, false otherwise
     */
    public boolean deleteRubricItem(int id) {
        if (id <= 0) return false;

        String sql = "DELETE FROM rubricItems WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**********
     * <p> Method: getRubricItem(int id) </p>
     *
     * <p> Description: Get a specific rubric item by id. </p>
     *
     * @param id the id of the rubric item
     * @return the rubric item, or null if not found
     */
    public RubricItem getRubricItem(int id) {
        if (id <= 0) return null;

        String sql = "SELECT id, description, maxScore, weight FROM rubricItems WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new RubricItem(
                    rs.getInt("id"),
                    rs.getString("description"),
                    rs.getInt("maxScore"),
                    rs.getDouble("weight")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    

}
