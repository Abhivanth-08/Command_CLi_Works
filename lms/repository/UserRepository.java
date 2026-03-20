package repository;

import model.*;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class UserRepository {
    private Map<String, User> users = new HashMap<>();
    private final String FILE_NAME = "users.txt";

    public UserRepository() {
        loadFromFile();
    }

    public void addUser(User user) {
        users.put(user.getEmail(), user);
        saveToFile();
    }

    public User getUserByEmail(String email) {
        return users.get(email);
    }

    public List<Borrower> getAllBorrowers() {
        return users.values().stream()
                .filter(u -> u instanceof Borrower)
                .map(u -> (Borrower) u)
                .collect(Collectors.toList());
    }

    private void loadFromFile() {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                String role = parts[0];
                String email = parts[1];
                String pwd = parts[2];
                String name = parts[3];

                if (role.equals("ADMIN")) {
                    users.put(email, new Admin(email, pwd, name));
                } else {
                    Borrower b = new Borrower(email, pwd, name);
                    if (parts.length > 4) b.setSecurityDeposit(Double.parseDouble(parts[4]));
                    if (parts.length > 5) b.setMembershipCardLost(Boolean.parseBoolean(parts[5]));
                    if (parts.length > 6) b.setFineLimit(Double.parseDouble(parts[6]));
                    users.put(email, b);
                }
            }
        } catch (IOException e) {
            System.err.println("Could not load users: " + e.getMessage());
        }
    }

    private void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (User u : users.values()) {
                StringBuilder sb = new StringBuilder();
                sb.append(u.getRole()).append(",")
                  .append(u.getEmail()).append(",")
                  .append(u.getPassword()).append(",")
                  .append(u.getName());
                
                if (u instanceof Borrower) {
                    Borrower b = (Borrower) u;
                    sb.append(",").append(b.getSecurityDeposit())
                      .append(",").append(b.isMembershipCardLost())
                      .append(",").append(b.getFineLimit());
                }
                pw.println(sb.toString());
            }
        } catch (IOException e) {
            System.err.println("Could not save users: " + e.getMessage());
        }
    }
}
