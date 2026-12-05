package model;

public final class Validator {
    public static final int MIN_PASSWORD_LENGTH = 5;
    private static final String[] PHONE_PREFIXES = {"017", "016", "018", "019", "013", "015"};

    private Validator() {
    }

    public static String checkUsername(String username) {
        if (username == null || username.trim().isEmpty()) return "Username is required.";
        String u = username.trim();
        if (u.length() < 3) return "Username must be at least 3 characters.";
        if (!u.matches("[A-Za-z0-9_.]+")) return "Username can only have letters, numbers, dot and underscore.";
        return null;
    }

    public static String checkPassword(String password) {
        if (password == null || password.trim().isEmpty()) return "Password is required.";
        if (password.trim().length() < MIN_PASSWORD_LENGTH) {
            return "Password must be at least " + MIN_PASSWORD_LENGTH + " characters.";
        }
        return null;
    }

    public static String checkFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) return "Full name is required.";
        String n = fullName.trim();
        if (n.length() < 2) return "Full name is too short.";
        if (!n.matches("[\\p{L} .'-]+")) return "Full name can only have letters and spaces.";
        return null;
    }

    public static String checkEmail(String email) {
        if (email == null || email.trim().isEmpty()) return "Email is required.";
        if (!email.trim().matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")) {
            return "Please enter a valid email address.";
        }
        return null;
    }

    public static String checkPhone(String phone) {
        String message = "Phone number must be 11 digits and start with 017, 016, 018, 019, 013 or 015.";
        if (phone == null || phone.trim().isEmpty()) return message;
        String p = phone.trim();
        if (!p.matches("[0-9]{11}")) return message;
        for (String prefix : PHONE_PREFIXES) {
            if (p.startsWith(prefix)) return null;
        }
        return message;
    }

    public static String checkAddress(String address) {
        if (address == null || address.trim().isEmpty()) return "Address is required.";
        if (address.trim().length() < 5) return "Please enter a complete address.";
        return null;
    }

    public static String checkProfile(String fullName, String email, String phone, String address) {
        String error = checkFullName(fullName);
        if (error == null) error = checkEmail(email);
        if (error == null) error = checkPhone(phone);
        if (error == null) error = checkAddress(address);
        return error;
    }

    public static String checkNewUser(String username, String password, String fullName, String email, String phone, String address) {
        String error = checkUsername(username);
        if (error == null) error = checkPassword(password);
        if (error == null) error = checkProfile(fullName, email, phone, address);
        return error;
    }
}
