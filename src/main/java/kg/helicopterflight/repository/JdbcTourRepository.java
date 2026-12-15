package kg.helicopterflight.repository;

import kg.helicopterflight.model.Tour;
import kg.helicopterflight.model.TourDeparture;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcTourRepository implements TourRepository {

    private static final RowMapper<Tour> TOUR_MAPPER = (rs, rowNum) -> {
        Tour t = new Tour();
        t.setId(rs.getLong("id"));
        t.setRegionId(rs.getLong("region_id"));
        t.setDurationDays(rs.getInt("duration_days"));
        t.setPricePerPerson(rs.getBigDecimal("price_per_person"));
        t.setChildPercent(rs.getInt("child_percent"));
        t.setMaxGroupSize(rs.getInt("max_group_size"));
        t.setActive(rs.getBoolean("active"));
        t.setImageUrl(rs.getString("image_url"));
        return t;
    };

    private static final RowMapper<TourDeparture> DEPARTURE_MAPPER = (rs, rowNum) -> {
        TourDeparture d = new TourDeparture();
        d.setId(rs.getLong("id"));
        d.setTourId(rs.getLong("tour_id"));
        d.setStartDate(rs.getDate("start_date").toLocalDate());
        d.setSeatsTotal(rs.getInt("seats_total"));
        return d;
    };

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert tourInsert;
    private final SimpleJdbcInsert departureInsert;

    public JdbcTourRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.tourInsert = new SimpleJdbcInsert(jdbc).withTableName("tour").usingGeneratedKeyColumns("id");
        this.departureInsert = new SimpleJdbcInsert(jdbc).withTableName("tour_departure").usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Tour> findAll() {
        return jdbc.query("SELECT * FROM tour ORDER BY id", TOUR_MAPPER);
    }

    @Override
    public Optional<Tour> findById(Long id) {
        return jdbc.query("SELECT * FROM tour WHERE id = ?", TOUR_MAPPER, id).stream().findFirst();
    }

    @Override
    public Tour save(Tour t) {
        if (t.getId() == null) {
            Map<String, Object> v = new HashMap<>();
            v.put("region_id", t.getRegionId());
            v.put("duration_days", t.getDurationDays());
            v.put("price_per_person", t.getPricePerPerson());
            v.put("child_percent", t.getChildPercent());
            v.put("max_group_size", t.getMaxGroupSize());
            v.put("active", t.isActive());
            v.put("image_url", t.getImageUrl());
            t.setId(tourInsert.executeAndReturnKey(v).longValue());
        } else {
            jdbc.update("UPDATE tour SET region_id = ?, duration_days = ?, price_per_person = ?, child_percent = ?, "
                            + "max_group_size = ?, active = ?, image_url = ? WHERE id = ?",
                    t.getRegionId(), t.getDurationDays(), t.getPricePerPerson(), t.getChildPercent(),
                    t.getMaxGroupSize(), t.isActive(), t.getImageUrl(), t.getId());
        }
        return t;
    }

    @Override
    public void deleteById(Long id) {
        jdbc.update("DELETE FROM tour_helicopter WHERE tour_id = ?", id);
        jdbc.update("DELETE FROM tour_departure WHERE tour_id = ?", id);
        jdbc.update("DELETE FROM tour WHERE id = ?", id);
    }

    @Override
    public List<TourDeparture> findDepartures(Long tourId) {
        return jdbc.query("SELECT * FROM tour_departure WHERE tour_id = ? ORDER BY start_date", DEPARTURE_MAPPER, tourId);
    }

    @Override
    public Optional<TourDeparture> findDepartureById(Long departureId) {
        return jdbc.query("SELECT * FROM tour_departure WHERE id = ?", DEPARTURE_MAPPER, departureId).stream().findFirst();
    }

    @Override
    public TourDeparture saveDeparture(TourDeparture d) {
        Map<String, Object> v = new HashMap<>();
        v.put("tour_id", d.getTourId());
        v.put("start_date", Date.valueOf(d.getStartDate()));
        v.put("seats_total", d.getSeatsTotal());
        d.setId(departureInsert.executeAndReturnKey(v).longValue());
        return d;
    }

    @Override
    public void deleteDeparture(Long departureId) {
        jdbc.update("DELETE FROM tour_departure WHERE id = ?", departureId);
    }

    @Override
    public List<Long> findHelicopterIds(Long tourId) {
        return jdbc.queryForList("SELECT helicopter_id FROM tour_helicopter WHERE tour_id = ?", Long.class, tourId);
    }

    @Override
    public void replaceHelicopters(Long tourId, List<Long> helicopterIds) {
        jdbc.update("DELETE FROM tour_helicopter WHERE tour_id = ?", tourId);
        for (Long helicopterId : helicopterIds) {
            jdbc.update("INSERT INTO tour_helicopter (tour_id, helicopter_id) VALUES (?, ?)", tourId, helicopterId);
        }
    }

    @Override
    public long countSeatsTaken(Long departureId) {
        Long n = jdbc.queryForObject("SELECT COALESCE(SUM(adults + children), 0) FROM booking "
                + "WHERE departure_id = ? AND status IN ('PAID', 'COMPLETED')", Long.class, departureId);
        return n == null ? 0 : n;
    }

    @Override
    public long countBookingsOfTour(Long tourId) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM booking b JOIN tour_departure d ON b.departure_id = d.id "
                + "WHERE d.tour_id = ?", Long.class, tourId);
        return n == null ? 0 : n;
    }

    @Override
    public long countBookingsOfDeparture(Long departureId) {
        Long n = jdbc.queryForObject("SELECT COUNT(*) FROM booking WHERE departure_id = ?", Long.class, departureId);
        return n == null ? 0 : n;
    }
}
