package inputValidator;

public class nameValidator {

    /**
     * Returns "" if valid; otherwise a message describing the problem.
     * Rules:
     * - Blank is allowed (lets user clear a field, e.g., Middle Name)
     * - If not blank: 1–50 chars; letters, spaces, hyphens (-), apostrophes (')
     */
    public String evaluateName(String label, String input) {
        String s = (input == null) ? "" : input.trim();

        // Allow blank (user can clear the field)
        if (s.isEmpty()) return "";

        if (s.length() > 50) {
            return label + " must be 1–50 characters.";
        }

        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetter(c) || c == ' ' || c == '-' || c == '\'') continue;
            return label + " may contain only letters, spaces, hyphens (-), or apostrophes (').";
        }

        return "";
    }

    /** Utility: collapse multiple spaces to a single space (for storing/display). */
    public String normalizeSpaces(String input) {
        if (input == null) return "";
        return input.trim().replaceAll("\\s+", " ");
    }
}
