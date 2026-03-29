package Stadnina;

import java.util.HashMap;
import java.util.Map;

public class UserManager {
    public enum UserRole { ADMIN, USER, NONE }

    private Map<String, String> adminAccounts = new HashMap<>();
    private Map<String, String> userAccounts = new HashMap<>();

    public UserManager() {
        adminAccounts.put("admin", "admin123");

        userAccounts.put("user", "user123");
        userAccounts.put("jan", "haslo");
    }

    public UserRole authenticate(String login, String password) {
        if (login == null || password == null) return UserRole.NONE;

        if (adminAccounts.containsKey(login) && adminAccounts.get(login).equals(password)) {
            return UserRole.ADMIN;
        }

        if (userAccounts.containsKey(login) && userAccounts.get(login).equals(password)) {
            return UserRole.USER;
        }

        return UserRole.NONE;
    }
}
