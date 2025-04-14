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
                "CREATE TABLE IF NOT EXISTS image_repository ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "name VARCHAR(255) NOT NULL, "
                + "data BYTEA NOT NULL, "
                + "size TEXT NOT NULL, "
                + "type TEXT NOT NULL, "
                + "user_id BIGINT NOT NULL, "
                + "likes INTEGER NOT NULL,"
                + "comments TEXT DEFAULT '[]',"
                + "histogram_2d vector, "
                + "histogram_3d vector "
                + ")";
            jdbcTemplate.execute(createTableSQL);
        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
        }    
    }
}
