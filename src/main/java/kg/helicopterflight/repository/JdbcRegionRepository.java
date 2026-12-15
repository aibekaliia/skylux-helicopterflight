package kg.helicopterflight.repository;

import kg.helicopterflight.model.Region;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcRegionRepository implements RegionRepository {

    private static final RowMapper<Region> MAPPER = (rs, rowNum) -> {
        Region r = new Region();
        r.setId(rs.getLong("id"));
        r.setCode(rs.getString("region_code"));
        r.setImageUrl(rs.getString("image_url"));
        return r;
    };

    private final JdbcTemplate jdbc;

    public JdbcRegionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Region> findAll() {
        return jdbc.query("SELECT * FROM region ORDER BY id", MAPPER);
    }

    @Override
    public Optional<Region> findById(Long id) {
        return jdbc.query("SELECT * FROM region WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<Region> findByCode(String code) {
        return jdbc.query("SELECT * FROM region WHERE region_code = ?", MAPPER, code).stream().findFirst();
    }
}
