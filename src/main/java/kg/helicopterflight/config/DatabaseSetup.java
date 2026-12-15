package kg.helicopterflight.config;

import java.util.List;
import javax.sql.DataSource;
import org.springframework.boot.autoconfigure.sql.init.SqlDataSourceScriptDatabaseInitializer;
import org.springframework.boot.sql.init.DatabaseInitializationMode;
import org.springframework.boot.sql.init.DatabaseInitializationSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/** Creates and fills the database only once, so the saved data survives a restart. */
@Configuration
public class DatabaseSetup {

    @Bean
    public SqlDataSourceScriptDatabaseInitializer databaseInitializer(DataSource dataSource) {
        Integer tables = new JdbcTemplate(dataSource).queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'REVIEW'", Integer.class);
        DatabaseInitializationSettings settings = new DatabaseInitializationSettings();
        settings.setSchemaLocations(List.of("classpath:schema.sql"));
        settings.setDataLocations(List.of("classpath:data.sql"));
        settings.setMode(tables != null && tables > 0
                ? DatabaseInitializationMode.NEVER : DatabaseInitializationMode.ALWAYS);
        return new SqlDataSourceScriptDatabaseInitializer(dataSource, settings);
    }
}
