package Service;

import model.User;

public class AuthService {

    private repository.UserRepository userRepository;

    public AuthService(repository.UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User login(String email, String password) {
        User user = userRepository.getUserByEmail(email);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public void logout() {
        // No session management in console app for now
    }
}

