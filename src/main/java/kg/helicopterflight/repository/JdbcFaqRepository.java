package kg.helicopterflight.repository;

import kg.helicopterflight.model.FaqItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcFaqRepository implements FaqRepository {

    private static final RowMapper<FaqItem> MAPPER = (rs, rowNum) -> {
        FaqItem f = new FaqItem();
        f.setId(rs.getLong("id"));
        f.setSortOrder(rs.getInt("sort_order"));
        return f;
    };

    private final JdbcTemplate jdbc;

    public JdbcFaqRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<FaqItem> findAll() {
        return jdbc.query("SELECT * FROM faq_item ORDER BY sort_order", MAPPER);
    }
}
