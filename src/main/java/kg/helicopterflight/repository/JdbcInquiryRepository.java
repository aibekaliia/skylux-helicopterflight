package kg.helicopterflight.repository;

import kg.helicopterflight.model.Inquiry;
import kg.helicopterflight.model.InquiryStatus;
import kg.helicopterflight.model.InquiryType;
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
public class JdbcInquiryRepository implements InquiryRepository {

    private static final RowMapper<Inquiry> MAPPER = (rs, rowNum) -> {
        Inquiry q = new Inquiry();
        q.setId(rs.getLong("id"));
        long userId = rs.getLong("user_id");
        q.setUserId(rs.wasNull() ? null : userId);
        q.setType(InquiryType.valueOf(rs.getString("inquiry_type")));
        q.setFullName(rs.getString("full_name"));
        q.setEmail(rs.getString("email"));
        q.setPhone(rs.getString("phone"));
        q.setMessage(rs.getString("message"));
        q.setAdults(rs.getInt("adults"));
        q.setChildren(rs.getInt("children"));
        q.setPreferredDates(rs.getString("preferred_dates"));
        long helicopterId = rs.getLong("helicopter_id");
        q.setHelicopterId(rs.wasNull() ? null : helicopterId);
        long tourId = rs.getLong("tour_id");
        q.setTourId(rs.wasNull() ? null : tourId);
        q.setStatus(InquiryStatus.valueOf(rs.getString("status")));
        q.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return q;
    };

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcInquiryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insert = new SimpleJdbcInsert(jdbc).withTableName("inquiry").usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Inquiry> findAll() {
        return jdbc.query("SELECT * FROM inquiry ORDER BY created_at DESC, id DESC", MAPPER);
    }

    @Override
    public Optional<Inquiry> findById(Long id) {
        return jdbc.query("SELECT * FROM inquiry WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public Inquiry save(Inquiry q) {
        Map<String, Object> v = new HashMap<>();
        v.put("user_id", q.getUserId());
        v.put("inquiry_type", q.getType().name());
        v.put("full_name", q.getFullName());
        v.put("email", q.getEmail());
        v.put("phone", q.getPhone());
        v.put("message", q.getMessage());
        v.put("adults", q.getAdults());
        v.put("children", q.getChildren());
        v.put("preferred_dates", q.getPreferredDates());
        v.put("helicopter_id", q.getHelicopterId());
        v.put("tour_id", q.getTourId());
        v.put("status", q.getStatus().name());
        v.put("created_at", Timestamp.valueOf(q.getCreatedAt()));
        q.setId(insert.executeAndReturnKey(v).longValue());
        return q;
    }

    @Override
    public void updateStatus(Long id, InquiryStatus status) {
        jdbc.update("UPDATE inquiry SET status = ? WHERE id = ?", status.name(), id);
    }
}
