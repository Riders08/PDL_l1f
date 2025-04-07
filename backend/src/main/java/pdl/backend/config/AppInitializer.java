package pdl.backend.config;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;

import pdl.backend.UsersDao;
import pdl.backend.ImageDao;

@Configuration
public class AppInitializer {

    @Autowired
    private UsersDao usersDao;
    @Autowired
    private ImageDao imageDao;

    @EventListener(ApplicationReadyEvent.class)
    public void initApp() {
        usersDao.init();
        imageDao.init();
    }
}