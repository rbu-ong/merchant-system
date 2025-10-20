public class Session {
    public static User currentUser = null;

    public static boolean isAdmin() {
        return currentUser != null && "admin".equalsIgnoreCase(currentUser.getRole());
    }

    public static String getUsername() {
        return currentUser != null ? currentUser.getUsername() : "Guest";
    }

    public static void logout() {
        currentUser = null;
    }
}
