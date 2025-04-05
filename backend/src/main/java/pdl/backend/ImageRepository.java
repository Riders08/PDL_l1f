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
            String createTableSQL = 
                "CREATE TABLE IF NOT EXISTS image_repository_test ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "name VARCHAR(255) NOT NULL, "
                + "data BYTEA NOT NULL, "
                + "size TEXT NOT NULL, "
                + "type TEXT NOT NULL, "
                + "user_id BIGINT NOT NULL, "
                + "histogram_2d INTEGER[][], "
                + "histogram_3d INTEGER[][][], "
                + "test vector(360)"
                + ")";
            jdbcTemplate.execute(createTableSQL);
        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
        }    
    }
}
