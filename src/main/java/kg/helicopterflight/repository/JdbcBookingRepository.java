package kg.helicopterflight.repository;

import kg.helicopterflight.model.Booking;
import kg.helicopterflight.model.BookingStatus;
import kg.helicopterflight.model.BookingType;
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
public class JdbcBookingRepository implements BookingRepository {

    private static final RowMapper<Booking> MAPPER = (rs, rowNum) -> {
        Booking b = new Booking();
        b.setId(rs.getLong("id"));
        b.setUserId(rs.getLong("user_id"));
        b.setType(BookingType.valueOf(rs.getString("booking_type")));
        long helicopterId = rs.getLong("helicopter_id");
        b.setHelicopterId(rs.wasNull() ? null : helicopterId);
        long departureId = rs.getLong("departure_id");
        b.setDepartureId(rs.wasNull() ? null : departureId);
        Timestamp start = rs.getTimestamp("flight_start");
        b.setFlightStart(start == null ? null : start.toLocalDateTime());
        b.setFlightHours(rs.getInt("flight_hours"));
        b.setAdults(rs.getInt("adults"));
        b.setChildren(rs.getInt("children"));
        b.setTotalPrice(rs.getBigDecimal("total_price"));
        b.setStatus(BookingStatus.valueOf(rs.getString("status")));
        b.setPaymentReference(rs.getString("payment_reference"));
        b.setCardLast4(rs.getString("card_last4"));
        b.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return b;
    };

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcBookingRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insert = new SimpleJdbcInsert(jdbc).withTableName("booking").usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Booking> findAll() {
        return jdbc.query("SELECT * FROM booking ORDER BY created_at DESC, id DESC", MAPPER);
    }

    @Override
    public Optional<Booking> findById(Long id) {
        return jdbc.query("SELECT * FROM booking WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<Booking> findByUserId(Long userId) {
        return jdbc.query("SELECT * FROM booking WHERE user_id = ? ORDER BY created_at DESC, id DESC", MAPPER, userId);
    }

    @Override
    public List<Booking> findActiveRentByHelicopterId(Long helicopterId) {
        return jdbc.query("SELECT * FROM booking WHERE helicopter_id = ? AND booking_type = 'RENT' AND status = 'PAID'",
                MAPPER, helicopterId);
    }

    @Override
    public Booking save(Booking b) {
        Map<String, Object> v = new HashMap<>();
        v.put("user_id", b.getUserId());
        v.put("booking_type", b.getType().name());
        v.put("helicopter_id", b.getHelicopterId());
        v.put("departure_id", b.getDepartureId());
        v.put("flight_start", b.getFlightStart() == null ? null : Timestamp.valueOf(b.getFlightStart()));
        v.put("flight_hours", b.getFlightHours());
        v.put("adults", b.getAdults());
        v.put("children", b.getChildren());
        v.put("total_price", b.getTotalPrice());
        v.put("status", b.getStatus().name());
        v.put("payment_reference", b.getPaymentReference());
        v.put("card_last4", b.getCardLast4());
        v.put("created_at", Timestamp.valueOf(b.getCreatedAt()));
        b.setId(insert.executeAndReturnKey(v).longValue());
        return b;
    }

    @Override
    public void updateStatus(Long bookingId, BookingStatus status) {
        jdbc.update("UPDATE booking SET status = ? WHERE id = ?", status.name(), bookingId);
    }

    @Override
    public long countByHelicopterId(Long helicopterId) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM booking WHERE helicopter_id = ?", Long.class, helicopterId);
        return n == null ? 0 : n;
    }
}
