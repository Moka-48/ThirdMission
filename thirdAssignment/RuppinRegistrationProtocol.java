package java3;

import java.util.Locale;
import java.util.Map;

public class RuppinRegistrationProtocol {

    // States
    private enum State {
        ASK_REGISTER,
        REG_USERNAME,
        REG_PASSWORD,
        REG_STATUS,
        REG_YEARS,
        LOGIN_USERNAME,
        LOGIN_PASSWORD,
        ASK_UPDATE,
        UPD_USERNAME_Q,
        UPD_USERNAME_VAL,
        UPD_PASSWORD_Q,
        UPD_PASSWORD_VAL,
        UPD_YEARS_Q,
        UPD_YEARS_VAL,
        UPD_STATUS_Q,
        UPD_STATUS_VAL,
        DONE
    }

    private State state = State.ASK_REGISTER;

    // Shared users map (server owns it)
    private final Map<String, Client> users;

    // Session temp
    private String tempUsername;
    private String tempPassword;
    private String tempStatus;
    private int tempYears;

    private Client loggedIn; // after login/register

    public RuppinRegistrationProtocol(Map<String, Client> users) {
        this.users = users;
    }

    public boolean isDone() {
        return state == State.DONE;
    }

    public String processInput(String inputRaw) {
        String input = (inputRaw == null) ? "" : inputRaw.trim();
        String low = input.toLowerCase(Locale.ROOT);

        switch (state) {
            case ASK_REGISTER:
                state = State.ASK_REGISTER;
                // First message
                state = State.ASK_REGISTER;
                // After sending once, next input is processed here again (fine)
                if (inputRaw == null) {
                    return "Do you want to register? (yes/no)";
                }
                if (low.equals("yes")) {
                    state = State.REG_USERNAME;
                    return "Enter a username:";
                }
                if (low.equals("no")) {
                    state = State.LOGIN_USERNAME;
                    return "Username:";
                }
                return "Please type yes/no. Do you want to register? (yes/no)";

            case REG_USERNAME:
                if (input.isEmpty()) return "Username cannot be empty. Enter a username:";
                if (users.containsKey(input)) {
                    return "Name not OK. Username exists. Choose a different name:";
                }
                tempUsername = input;
                state = State.REG_PASSWORD;
                return "OK. Enter a strong password:";

            case REG_PASSWORD:
                if (!isStrongPassword(input)) {
                    return "Password not OK. Need: >=9 chars, at least 1 uppercase, 1 lowercase, 1 digit. Enter again:";
                }
                tempPassword = input;
                state = State.REG_STATUS;
                return "What is your academic status? (student/teacher/other)";

            case REG_STATUS:
                if (!isValidStatus(low)) {
                    return "Status not valid. Choose: student/teacher/other";
                }
                tempStatus = low;
                state = State.REG_YEARS;
                return "How many years have you been at Ruppin?";

            case REG_YEARS:
                Integer years = parseIntSafe(input);
                if (years == null || years < 0) return "Years must be a non-negative number. Enter number of years:";
                tempYears = years;

                // Save user
                Client ci = new Client(tempUsername, tempPassword, tempStatus, tempYears);
                users.put(tempUsername, ci);
                loggedIn = ci;

                state = State.DONE;
                return "Registration complete.";

            case LOGIN_USERNAME:
                if (!users.containsKey(input)) {
                    return "User not found. Username:";
                }
                tempUsername = input;
                state = State.LOGIN_PASSWORD;
                return "Password:";

            case LOGIN_PASSWORD:
                Client existing = users.get(tempUsername);
                if (existing == null) { // rare race
                    state = State.LOGIN_USERNAME;
                    return "User not found. Username:";
                }
                if (!existing.getPassword().equals(input)) {
                    return "Wrong password. Password:";
                }
                loggedIn = existing;
                state = State.ASK_UPDATE;
                return "Welcome back, " + loggedIn.getUsername() +
                	       ". Last time you defined yourself as " + loggedIn.getAcademicStatus() +
                	       " for " + loggedIn.getYearsAtRuppin() + " years. " +
                	       "Do you want to update your information? (yes/no)";

            case ASK_UPDATE:
                if (low.equals("no")) {
                    state = State.DONE;
                    return "Bye.";
                }
                if (low.equals("yes")) {
                    state = State.UPD_USERNAME_Q;
                    return "Do you want to change your username? (yes/no)";
                }
                return "Please type yes/no. Do you want to update your information? (yes/no)";

            case UPD_USERNAME_Q:
                if (low.equals("no")) {
                    state = State.UPD_PASSWORD_Q;
                    return "Do you want to change your password? (yes/no)";
                }
                if (low.equals("yes")) {
                    state = State.UPD_USERNAME_VAL;
                    return "Enter new username:";
                }
                return "Please type yes/no. Do you want to change your username? (yes/no)";

            case UPD_USERNAME_VAL:
                if (input.isEmpty()) return "Username cannot be empty. Enter new username:";
                if (users.containsKey(input)) {
                    return "Name not OK. Username exists. Choose a different name:";
                }
                // Update map key safely
                users.remove(loggedIn.getUsername());
                loggedIn.setUsername(input);
                users.put(loggedIn.getUsername(), loggedIn);

                state = State.UPD_PASSWORD_Q;
                return "Username updated successfully.Do you want to change your password? (yes/no)";

            case UPD_PASSWORD_Q:
                if (low.equals("no")) {
                    state = State.UPD_YEARS_Q;
                    return "Do you want to update your years of study? (yes/no)";
                }
                if (low.equals("yes")) {
                    state = State.UPD_PASSWORD_VAL;
                    return "Enter new password:";
                }
                return "Please type yes/no. Do you want to change your password? (yes/no)";

            case UPD_PASSWORD_VAL:
                if (!isStrongPassword(input)) {
                    return "Password not OK. Need: >=9 chars, at least 1 uppercase, 1 lowercase, 1 digit. Enter again:";
                }
                loggedIn.setPassword(input);
                state = State.UPD_YEARS_Q;
                return "Password updated successfully.Do you want to update your years of study? (yes/no)";

            case UPD_YEARS_Q:
                if (low.equals("no")) {
                    state = State.UPD_STATUS_Q;
                    return "Do you want to update your academic status? (yes/no)";
                }
                if (low.equals("yes")) {
                    state = State.UPD_YEARS_VAL;
                    return "Enter number of years:";
                }
                return "Please type yes/no. Do you want to update your years of study? (yes/no)";

            case UPD_YEARS_VAL:
                Integer y = parseIntSafe(input);
                if (y == null || y < 0) return "Years must be a non-negative number. Enter number of years:";
                loggedIn.setYearsAtRuppin(y);
                state = State.UPD_STATUS_Q;
                return "Years of study updated successfully.Do you want to update your academic status? (yes/no)";

            case UPD_STATUS_Q:
                if (low.equals("no")) {
                    state = State.DONE;
                    return "Thanks. Your information has been updated.";
                }
                if (low.equals("yes")) {
                    state = State.UPD_STATUS_VAL;
                    return "Enter status (student/teacher/other):";
                }
                return "Please type yes/no. Do you want to update your academic status? (yes/no)";

            case UPD_STATUS_VAL:
                if (!isValidStatus(low)) {
                    return "Status not valid. Choose: student/teacher/other";
                }
                loggedIn.setAcademicStatus(low);
                state = State.DONE;
                return "Thanks. Your information has been updated.";

            case DONE:
            default:
                return "Bye.";
        }
    }

    private boolean isValidStatus(String s) {
        return s.equals("student") || s.equals("teacher") || s.equals("other");
    }

    private Integer parseIntSafe(String s) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isStrongPassword(String p) {
        if (p == null || p.length() < 9) return false;
        boolean hasUpper = false, hasLower = false, hasDigit = false;
        for (char c : p.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        return hasUpper && hasLower && hasDigit;
    }
}