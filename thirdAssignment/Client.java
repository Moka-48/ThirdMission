package java3;

public class Client {
    private String username;
    private String password;
    private String academicStatus; // student/teacher/other
    private int yearsAtRuppin;

    // Constructor to initialize a new client
    public Client(String username, String password, String academicStatus, int yearsAtRuppin) {
        this.username = username;
        this.password = password;
        this.academicStatus = academicStatus;
        this.yearsAtRuppin = yearsAtRuppin;
    }

    // Getter for username
    public String getUsername() {
        return username;
    }

    // Getter for password
    public String getPassword() {
        return password;
    }

    // Getter for academic status
    public String getAcademicStatus() {
        return academicStatus;
    }

    // Getter for years at Ruppin
    public int getYearsAtRuppin() {
        return yearsAtRuppin;
    }

    // Setter for username
    public void setUsername(String username) {
        this.username = username;
    }

    // Setter for password
    public void setPassword(String password) {
        this.password = password;
    }

    // Setter for academic status
    public void setAcademicStatus(String academicStatus) {
        this.academicStatus = academicStatus;
    }

    // Setter for years at Ruppin
    public void setYearsAtRuppin(int yearsAtRuppin) {
        this.yearsAtRuppin = yearsAtRuppin;
    }

    // Override equals to compare clients by username
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Client client = (Client) obj;
        return username.equals(client.username);
    }

    // Override hashCode to work with equals
    @Override
    public int hashCode() {
        return username.hashCode();
    }

    // Override toString for debugging and printing client info
    @Override
    public String toString() {
        return "Client{" +
                "username='" + username + '\'' +
                ", academicStatus='" + academicStatus + '\'' +
                ", yearsAtRuppin=" + yearsAtRuppin +
                '}';
    }
}