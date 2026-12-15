package kg.helicopterflight.repository;

import kg.helicopterflight.model.Helicopter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcHelicopterRepository implements HelicopterRepository {

    private static final RowMapper<Helicopter> MAPPER = (rs, rowNum) -> {
        Helicopter h = new Helicopter();
        h.setId(rs.getLong("id"));
        h.setBrand(rs.getString("brand"));
        h.setModel(rs.getString("model"));
        h.setProductionYear(rs.getInt("production_year"));
        h.setSeats(rs.getInt("seats"));
        h.setRangeKm(rs.getInt("range_km"));
        h.setCruiseSpeedKmh(rs.getInt("cruise_speed_kmh"));
        h.setForRent(rs.getBoolean("for_rent"));
        h.setForSale(rs.getBoolean("for_sale"));
        h.setRentPricePerHour(rs.getBigDecimal("rent_price_per_hour"));
        h.setSalePrice(rs.getBigDecimal("sale_price"));
        h.setAvailable(rs.getBoolean("available"));
        h.setImageUrl(rs.getString("image_url"));
        return h;
    };

    private final JdbcTemplate jdbc;
    private final SimpleJdbcInsert insert;

    public JdbcHelicopterRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.insert = new SimpleJdbcInsert(jdbc).withTableName("helicopter").usingGeneratedKeyColumns("id");
    }

    @Override
    public List<Helicopter> findAll() {
        return jdbc.query("SELECT * FROM helicopter ORDER BY id", MAPPER);
    }

    @Override
    public Optional<Helicopter> findById(Long id) {
        return jdbc.query("SELECT * FROM helicopter WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public Helicopter save(Helicopter h) {
        if (h.getId() == null) {
            Map<String, Object> v = new HashMap<>();
            v.put("brand", h.getBrand());
            v.put("model", h.getModel());
            v.put("production_year", h.getProductionYear());
            v.put("seats", h.getSeats());
            v.put("range_km", h.getRangeKm());
            v.put("cruise_speed_kmh", h.getCruiseSpeedKmh());
            v.put("for_rent", h.isForRent());
            v.put("for_sale", h.isForSale());
            v.put("rent_price_per_hour", h.getRentPricePerHour());
            v.put("sale_price", h.getSalePrice());
            v.put("available", h.isAvailable());
            v.put("image_url", h.getImageUrl());
            h.setId(insert.executeAndReturnKey(v).longValue());
        } else {
            jdbc.update("UPDATE helicopter SET brand = ?, model = ?, production_year = ?, seats = ?, range_km = ?, "
                            + "cruise_speed_kmh = ?, for_rent = ?, for_sale = ?, rent_price_per_hour = ?, sale_price = ?, "
                            + "available = ?, image_url = ? WHERE id = ?",
                    h.getBrand(), h.getModel(), h.getProductionYear(), h.getSeats(), h.getRangeKm(),
                    h.getCruiseSpeedKmh(), h.isForRent(), h.isForSale(), h.getRentPricePerHour(), h.getSalePrice(),
                    h.isAvailable(), h.getImageUrl(), h.getId());
        }
        return h;
    }

    @Override
    public void deleteById(Long id) {
        jdbc.update("DELETE FROM tour_helicopter WHERE helicopter_id = ?", id);
        jdbc.update("DELETE FROM helicopter WHERE id = ?", id);
    }
}
