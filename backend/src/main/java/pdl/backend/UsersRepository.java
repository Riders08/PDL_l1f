package pdl.backend;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UsersRepository implements InitializingBean {
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
 
    @Override
    public void afterPropertiesSet() throws Exception {
        try {
            String createUsersTableSQL = 
                "CREATE TABLE IF NOT EXISTS users_repository ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "username VARCHAR(255) NOT NULL, "
                + "password VARCHAR(255) NOT NULL, "
                + "isAdmin BOOLEAN NOT NULL, "
                + "images BIGINT[], "
                + "images_like BIGINT[], "
                + "our_comments TEXT DEFAULT '[]'"
                + ")";
            jdbcTemplate.execute(createUsersTableSQL);
        } catch (Exception e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
        } 
    }

}