package java3;

import java.util.List;


public class ValidationHelper {
    
   
    public static boolean isUsernameUnique(String username, List<Client> clientState) {
        synchronized (clientState) {
            for (Client client : clientState) {
                if (client.getUsername().equalsIgnoreCase(username)) {
                    return false; 
                }
            }
        }
        return true; 
    }
    
   
    public static boolean isPasswordStrong(String password) {
        // Check minimum length
        if (password.length() < 9) {
            return false;
        }
        
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        
        // Check each character
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        
        // Password is strong only if all conditions are met
        return hasUpper && hasLower && hasDigit;
    }
    
    // Method to get password validation error message
    public static String getPasswordError(String password) {
        if (password.length() < 9) {
            return "Password must be at least 9 characters long.";
        }
        if (!password.matches(".*[A-Z].*")) {
            return "Password must contain at least one uppercase letter.";
        }
        if (!password.matches(".*[a-z].*")) {
            return "Password must contain at least one lowercase letter.";
        }
        if (!password.matches(".*\\d.*")) {
            return "Password must contain at least one digit.";
        }
        return "Password is valid.";
    }
    
    // Method to find a client by username
    // Returns the client if found, null otherwise
    public static Client findClientByUsername(String username, List<Client> clientState) {
        synchronized (clientState) {
            for (Client client : clientState) {
                if (client.getUsername().equalsIgnoreCase(username)) {
                    return client;
                }
            }
        }
        return null; // Client not found
    }
}