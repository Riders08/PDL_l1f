package pdl.backend;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ImageRepository implements InitializingBean {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void afterPropertiesSet() throws Exception {
        try {
            jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS image_repository (id BIGSERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, data BYTEA NOT NULL, size TEXT NOT NULL, type TEXT NOT NULL)");
        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
        }    
    }
}
