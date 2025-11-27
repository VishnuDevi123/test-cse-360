package guiUserUpdate;

import inputValidator.passwordValidator;

public class Model {

    /**
     * Validate a password using the shared input validator.
     * @param password the proposed new password
     * @return empty string if valid; otherwise a human-readable error message
     */
    public static String checkPasswordDetail(String password) {
        passwordValidator pv = new passwordValidator();
        return pv.evaluatePassword(password); // "" means valid
    }

    /**
     * Convenience boolean for callers that only need pass/fail.
     */
    public static boolean checkPassword(String password) {
        return checkPasswordDetail(password).isEmpty();
    }
}
