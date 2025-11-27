package inputValidator;

public class emailValidator {
    /**
     * Returns "" when valid; otherwise a short error message.
     */
    public String evaluateEmail(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "*** ERROR *** The email is empty!";
        }
        // Simple, robust RFC-ish pattern good for product UIs
        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!input.matches(emailRegex)) {
            return "*** ERROR *** The email address is not valid!";
        }
        return "";
    }
}
