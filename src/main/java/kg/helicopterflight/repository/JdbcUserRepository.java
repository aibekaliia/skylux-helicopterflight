package kg.helicopterflight.repository;

import kg.helicopterflight.model.AppUser;
import kg.helicopterflight.model.Role;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcUserRepository implements UserRepository {

    private static final RowMapper<AppUser> MAPPER = (rs, rowNum) -> {
        AppUser u = new AppUser();
        u.setId(rs.getLong("id"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setPhone(rs.getString("phone"));
        u.setRole(Role.valueOf(rs.getString("user_role")));
        u.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return u;
    };

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcUserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insert = new SimpleJdbcInsert(jdbc).withTableName("app_user").usingGeneratedKeyColumns("id");
    }

    @Override
    public Optional<AppUser> findById(Long id) {
        return jdbc.query("SELECT * FROM app_user WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<AppUser> findByEmail(String email) {
        return jdbc.query("SELECT * FROM app_user WHERE LOWER(email) = LOWER(?)", MAPPER, email).stream().findFirst();
    }

    @Override
    public List<AppUser> findAll() {
        return jdbc.query("SELECT * FROM app_user ORDER BY id", MAPPER);
    }

    @Override
    public AppUser save(AppUser u) {
        if (u.getId() == null) {
            Map<String, Object> values = new HashMap<>();
            values.put("full_name", u.getFullName());
            values.put("email", u.getEmail());
            values.put("password_hash", u.getPasswordHash());
            values.put("phone", u.getPhone());
            values.put("user_role", u.getRole().name());
            values.put("created_at", Timestamp.valueOf(u.getCreatedAt()));
            u.setId(insert.executeAndReturnKey(values).longValue());
        } else {
            jdbc.update("UPDATE app_user SET full_name = ?, email = ?, phone = ?, user_role = ? WHERE id = ?",
                    u.getFullName(), u.getEmail(), u.getPhone(), u.getRole().name(), u.getId());
        }
        return u;
    }

    @Override
    public void updatePassword(Long id, String passwordHash) {
        jdbc.update("UPDATE app_user SET password_hash = ? WHERE id = ?", passwordHash, id);
    }
}
