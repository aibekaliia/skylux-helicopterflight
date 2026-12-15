package kg.helicopterflight.service;

import kg.helicopterflight.exception.ResourceNotFoundException;
import kg.helicopterflight.exception.ValidationException;
import kg.helicopterflight.model.AppUser;
import kg.helicopterflight.model.Role;
import kg.helicopterflight.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class UserService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public AppUser register(String fullName, String email, String phone, String password) {
        String name = fullName == null ? "" : fullName.trim();
        String mail = email == null ? "" : email.trim();
        if (name.length() < 2) {
            throw new ValidationException("Please enter your full name.");
        }
        if (!EMAIL.matcher(mail).matches()) {
            throw new ValidationException("Please enter a valid email address.");
        }
        if (password == null || password.length() < 6) {
            throw new ValidationException("The password must have at least 6 characters.");
        }
        if (userRepository.findByEmail(mail).isPresent()) {
            throw new ValidationException("An account with this email already exists.");
        }
        AppUser user = new AppUser();
        user.setFullName(name);
        user.setEmail(mail);
        user.setPhone(phone == null ? "" : phone.trim());
        user.setPasswordHash(passwordEncoder.encode(password)); // the password itself is never stored
        user.setRole(Role.CUSTOMER);
        return userRepository.save(user);
    }

    public AppUser login(String email, String password) {
        AppUser user = userRepository.findByEmail(email == null ? "" : email.trim())
                .orElseThrow(() -> new ValidationException("Wrong email or password."));
        if (password == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new ValidationException("Wrong email or password.");
        }
        return user;
    }

    public AppUser get(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    public java.util.Optional<AppUser> find(Long id) {
        return userRepository.findById(id);
    }

    /** Changes the password of a user. The current password must be correct. */
    public void changePassword(Long userId, String current, String fresh) {
        AppUser user = get(userId);
        if (fresh == null || fresh.length() < 6 || current == null
                || !passwordEncoder.matches(current, user.getPasswordHash())) {
            throw new ValidationException("Wrong current password, or the new one is too short.");
        }
        userRepository.updatePassword(userId, passwordEncoder.encode(fresh));
    }

    /** Creates the admin account at the first start. */
    public void ensureAdmin(String email, String password) {
        if (userRepository.findByEmail(email).isEmpty()) {
            AppUser admin = new AppUser();
            admin.setFullName("Administrator");
            admin.setEmail(email);
            admin.setPhone("");
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
    }
}
