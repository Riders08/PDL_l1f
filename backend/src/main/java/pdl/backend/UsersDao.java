package pdl.backend;

import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Objects;

import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import jakarta.annotation.PostConstruct;
import pdl.backend.imageprocessing.HistogramProcessing;

@Repository
public class UsersDao implements Dao<Users> {
	@Autowired
  	private JdbcTemplate jdbcTemplate;
	private static String TABLE_USERS = "users_repository";

	@Autowired
	@Lazy
	private ImageDao imageDao;
	public UsersDao(){

	}

	@PostConstruct
	public void init(){
		System.out.println("appel Initiliasation usersDao");
		Optional<Users> admin = retrieve(0);
		System.out.println("appel 0");
		if (admin.isEmpty()){
			createDefaultAdmin();
		}
	}

	@Override
	public Optional<Users> retrieve(long id){
		try{
			System.out.println("appel retrieve");
			String sql = "SELECT id, username, password, isAdmin, likes_images FROM " + TABLE_USERS + " WHERE id = ?";
			Users user = jdbcTemplate.queryForObject(sql, (rs, rowNum) -> 
				new Users(
				rs.getLong("id"),
				rs.getString("username"),
				rs.getString("password"),
				rs.getBoolean("isAdmin"),
				parseLikesImages(rs.getString("likes_images"))
			), id);
			return Optional.of(user);
		} catch(Exception e){
			System.err.println("Failed to retrieve user: " + e.getMessage() + ", id was " + id);
			return Optional.empty();
		}
	}

	public List<Users> retrieveAll(){
		try{
			String sql = "SELECT id, username, password, isAdmin, likes_images FROM " + TABLE_USERS;
			List<Users> users = jdbcTemplate.query(sql, (rs, rowNum) ->
				new Users(
					rs.getLong("id"),
					rs.getString("username"),
					rs.getString("password"),
					rs.getBoolean("isAdmin"),
					parseLikesImages(rs.getString("likes_images"))
				));
				return users;
		} catch(Exception e){
			System.err.println("Error initilisation Users => " + e.getMessage());
			return new ArrayList<>();
		}
	}

	private void createDefaultAdmin() {
        try {
            Users defaultAdmin = new Users(0, "admin", "Lucas&KyrianBOSS", true, null);
            String sql = "INSERT INTO users_repository (username, password, isAdmin) VALUES (?, ?, ?)";
            jdbcTemplate.update(sql, defaultAdmin.getUserName(), defaultAdmin.getPassword(), defaultAdmin.getRole());
            System.out.println("Administrateur par défaut créé avec succès.");
        } catch (Exception e) {
            System.err.println("Erreur lors de la création de l'administrateur par défaut : " + e.getMessage());
        }
    }

	@Override
	public void create( Users user){
		try {
			String sql_count = "SELECT COUNT(*) FROM " + TABLE_USERS + " WHERE username = ?";
			int count = jdbcTemplate.queryForObject(sql_count, Integer.class, user.getUserName());
			if (count > 0) {
				System.err.println("UsersName already used in database");
			} else {
				//Pourquoi essayer de hacher le mdp plus tard
				String sql = "INSERT INTO " + TABLE_USERS + " (username, password, isAdmin, likes_images) VALUES (?, ?, ?, ?)";
				jdbcTemplate.update(sql, user.getUserName(), user.getPassword(), user.getRole(), getLikedImagesString(user));
			}
		} catch (Exception e) {
			System.err.println("Failed to insert user: " + e.getMessage());
		}
    
	}

	@Override
	public void update(Users user, String[] params) { // je n'utilise pas params, c'est pour le update image
		String sql = "UPDATE " + TABLE_USERS + " SET username = ?, password = ?, isAdmin = ?, likes_images = ? WHERE id = ?";
		jdbcTemplate.update(sql, user.getUserName(), user.getPassword(), user.getRole(), getLikedImagesString(user), user.getId());

	}
	
	@Override
 	public void delete(Users user) {
		try {
			String sql = "DELETE FROM " + TABLE_USERS + " WHERE id = ?";
			jdbcTemplate.update(sql, user.getId());
		} catch (Exception e) {
			System.err.println("Failed to delete user: " + e.getMessage());
		}
	}


	public List<Image> getUserImages(long userId) {
		String sql = "SELECT id, name, data, size, type, user_id FROM images WHERE user_id = ?";
		return jdbcTemplate.query(sql, (rs, rowNum) -> 
			new Image(
				rs.getLong("id"),
				rs.getString("name"),
				rs.getBytes("data"),
				rs.getString("size"),
				MediaType.valueOf(rs.getString("type")),
				rs.getLong("user_id")
			), userId);
	}
	
    public List<Image> getLikedImages(Users user) {
		List<Image> likedImages = user.getImagesLikes();
		if (likedImages == null) {
			likedImages = new ArrayList<>();
		}
		return likedImages;
	}

    public void addLike(Users user, long imageId) {
        try {
            List<Image> likedImages = user.getImagesLikes();
			likedImages.add(imageDao.retrieve(imageId).get());
        } catch (Exception e) {
            System.err.println("Failed to add like: " + e.getMessage());
        }
    }

    public void removeLike(Users user, long imageId) {
        try {
            List<Image> likedImages = user.getImagesLikes();
			likedImages.removeIf(img -> img.getId() == imageId);
        } catch (Exception e) {
            System.err.println("Failed to remove like: " + e.getMessage());
        }
    }
	
	private String getLikedImagesString(Users user) {
        if (user.getImagesLikes() == null || user.getImagesLikes().isEmpty()) {
            return "";
        } else{
			return user.getImagesLikes().stream()
										.map(img -> String.valueOf(img.getId()))
									 	.collect(Collectors.joining(","));
		}
    }

	private List<Image> parseLikesImages(String likedImagesStr) {
        List<Image> likedImages = new ArrayList<>();
        if (likedImagesStr != null && !likedImagesStr.isEmpty()) {
            String[] likedIds = likedImagesStr.split(",");
            for (String id : likedIds) {
                try {
                    long imageId = Long.parseLong(id.trim());
                    Optional<Image> img = imageDao.retrieve(imageId);
                    img.ifPresent(likedImages::add);
                } catch (NumberFormatException e) {
                    System.err.println("Invalid image ID in liked images: " + id);
                }
            }
        }
        return likedImages;
    }
}
