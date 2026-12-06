import java.util.regex.Pattern;

public class Validator {
    private static final Pattern EMAIL    = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE    = Pattern.compile("^(\\+?88)?01[3-9]\\d{8}$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z][A-Za-z0-9_]{3,15}$");
    private static final Pattern NAME     = Pattern.compile("^[A-Za-z][A-Za-z .]{1,29}$");
    private static final Pattern PLATE    = Pattern.compile("^[A-Za-z0-9\\- ]{4,15}$");

    static boolean isValidName(String s) { return NAME.matcher(s).matches(); }

    static String normalize(String id) {
        return id.trim().replaceFirst("^\\+?88(?=01[3-9]\\d{8}$)", "");
    }

    static boolean isValidPlate(String s) { return PLATE.matcher(s).matches(); }

    static boolean isValidIdentifier(String s) {
        return EMAIL.matcher(s).matches() || PHONE.matcher(s).matches() || USERNAME.matcher(s).matches();
    }

    static String checkPassword(String p) {
        if (p.length() < 8)                    return "Password must be at least 8 characters.";
        if (p.matches(".*\\s.*"))               return "Password must not contain spaces.";
        if (!p.matches(".*[A-Z].*"))            return "Password needs an UPPERCASE letter.";
        if (!p.matches(".*[a-z].*"))            return "Password needs a lowercase letter.";
        if (!p.matches(".*\\d.*"))              return "Password needs a Number.";
        if (!p.matches(".*[^A-Za-z0-9].*"))    return "Password needs a Symbol like @ # $ % !";
        return null;
    }
}
