package kg.helicopterflight.repository;

import kg.helicopterflight.model.AppUser;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<AppUser> findById(Long id);
    Optional<AppUser> findByEmail(String email);
    List<AppUser> findAll();
    AppUser save(AppUser user);
    void updatePassword(Long id, String passwordHash);
}
