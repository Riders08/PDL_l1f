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
	private boolean isConnected = false;


	@Autowired
	@Lazy
	private ImageDao imageDao;
	public UsersDao(){

	}

	public void setTestMode(boolean isConnected) {
		this.isConnected = isConnected;
	}
	

	public void init(){
		//clearTable();

		System.out.println("appel Initiliasation usersDao");
		Optional<Users> admin = retrieve(1);
		if (admin.isEmpty()){
			createDefaultAdmin();
		}
		syncUsers(admin.get());
		for(Image image: admin.get().getOurImages()){
			System.out.println(image.getName());
		}
	}

	public void clearTable() {
		try {
		  String sql = "TRUNCATE TABLE " + TABLE_USERS + " RESTART IDENTITY";
		  jdbcTemplate.execute(sql);
		} catch (Exception e) {
			System.err.println("Failed to clear table_users: " + e.getMessage());
		}
	}

	@Override
	public Optional<Users> retrieve(long id){
		try{
			System.out.println("appel retrieve");
			String sql = "SELECT id, username, password, isAdmin, images_like FROM " + TABLE_USERS + " WHERE id = ?";
			Users user = jdbcTemplate.queryForObject(sql, (rs, rowNum) -> 
				new Users(
				rs.getLong("id"),
				rs.getString("username"),
				rs.getString("password"),
				rs.getBoolean("isAdmin"),
				parseLikesImages(rs.getArray("images_like"))
			), id);
			syncUsers(user);
			return Optional.of(user);
		} catch(Exception e){
			System.err.println("Failed to retrieve user: " + e.getMessage() + ", id was " + id);
			return Optional.empty();
		}
	}

	public Optional<Users> retrieve(String username, String password){
		try{
			System.out.println("appel retrieve, version connexion");
			String sql = "SELECT id, username, password, isAdmin, images_like FROM " + TABLE_USERS + " WHERE username = ? AND password = ?";
			Users user = jdbcTemplate.queryForObject(sql, (rs, rowNum) -> 
				new Users(
				rs.getLong("id"),
				rs.getString("username"),
				rs.getString("password"),
				rs.getBoolean("isAdmin"),
				parseLikesImages(rs.getArray("images_like"))
			), username, password);
			syncUsers(user);
			return Optional.of(user);
		} catch (Exception e){
			System.err.println("Failed to recup user with this informations " + e.getMessage() + ", username was " + username);
			return Optional.empty();
		}
	}

	public List<Users> retrieveAll(){
		try{
			String sql = "SELECT id, username, password, isAdmin, images_like FROM " + TABLE_USERS;
			List<Users> users = jdbcTemplate.query(sql, (rs, rowNum) ->
				new Users(
					rs.getLong("id"),
					rs.getString("username"),
					rs.getString("password"),
					rs.getBoolean("isAdmin"),
					parseLikesImages(rs.getArray("images_like"))
				));
				syncUsersAll(users);
				return users;
		} catch(Exception e){
			System.err.println("Error initilisation Users => " + e.getMessage());
			return new ArrayList<>();
		}
	}

	/*private void createDefaultAdmin() {
        try {
            Users defaultAdmin = new Users(0, "admin", "Lucas&KyrianBOSS", true, null);
            String sql = "INSERT INTO users_repository (username, password, isAdmin) VALUES (?, ?, ?)";
            jdbcTemplate.update(sql, defaultAdmin.getUserName(), defaultAdmin.getPassword(), defaultAdmin.getRole());
            System.out.println("Administrateur par défaut créé avec succès.");
        } catch (Exception e) {
            System.err.println("Erreur lors de la création de l'administrateur par défaut : " + e.getMessage());
        }
    }*/

	private void createDefaultAdmin() {
		try {
			String sql = "INSERT INTO users_repository (username, password, isAdmin) VALUES (?, ?, ?) RETURNING id";
			long adminId = jdbcTemplate.queryForObject(sql, Long.class, "admin", "Lucas&KyrianBOSS", true);
			System.out.println("Administrateur par défaut créé avec l'ID: " + adminId);
		} catch (Exception e) {
			System.err.println("Erreur lors de la création de l'administrateur par défaut : " + e.getMessage());
		}
	}
	

	@Override
	public void create(final Users user){
		try {
			String sql_count = "SELECT COUNT(*) FROM " + TABLE_USERS + " WHERE username = ?";
			int count = jdbcTemplate.queryForObject(sql_count, Integer.class, user.getUserName());
			if (count > 0) {
				System.err.println("UsersName already used in database");
			} else {
				//Pourquoi essayer de hacher le mdp plus tard
				String sql = "INSERT INTO " + TABLE_USERS + " (username, password, isAdmin, images_like) VALUES (?, ?, ?, ?)";
				jdbcTemplate.update(sql, user.getUserName(), user.getPassword(), user.getRole(), getLikedImagesArray(user));
			}
		} catch (Exception e) {
			System.err.println("Failed to insert user: " + e.getMessage());
		}
    
	}

	@Override
	public void update(Users user, String[] params) { // je n'utilise pas params, c'est pour le update image
		String sql = "UPDATE " + TABLE_USERS + " SET username = ?, password = ?, isAdmin = ?, images_like = ? WHERE id = ?";
		jdbcTemplate.update(sql, user.getUserName(), user.getPassword(), user.getRole(), getLikedImagesArray(user), user.getId());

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

	private void updateLikesInDB(Users user) {
		String sql = "UPDATE " + TABLE_USERS + " SET images_like = ? WHERE id = ?";
		jdbcTemplate.update(sql, getLikedImagesArray(user), user.getId());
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
	
	
	private java.sql.Array getLikedImagesArray(Users user) {
		try {
			List<Image> likedImages = user.getImagesLikes();
			Long[] likedImageIds = likedImages.stream()
											  .map(Image::getId)
											  .toArray(Long[]::new);
			return jdbcTemplate.getDataSource().getConnection().createArrayOf("BIGINT", likedImageIds);
		} catch (Exception e) {
			System.err.println("Erreur conversion likes_images: " + e.getMessage());
			return null;
		}
	}
	

	private List<Image> parseLikesImages(java.sql.Array sqlArray) {
		List<Image> likedImages = new ArrayList<>();
		if (sqlArray != null) {
			try {
				Long[] imageIds = (Long[]) sqlArray.getArray();
				for (Long imageId : imageIds) {
					imageDao.retrieve(imageId).ifPresent(likedImages::add);
				}
			} catch (Exception e) {
				System.err.println("Erreur lors de la conversion des likes_images: " + e.getMessage());
			}
		}
		return likedImages;
	}

	private void syncUsers(Users user) {
		try {
		  List<Image> images = imageDao.retrieveAll();
		  for (Image img : images) {
			if (img.getUser_id() == user.getId()){
				user.getOurImages().add(img);
			} 
		  }
		} catch (Exception e) {
		  System.err.println("Failed to sync user: " + e.getMessage());
		}
	}
	private void syncUsersAll(List<Users> users){
		try{
			List<Image> images = imageDao.retrieveAll();
			for(Users user: users){
				for(Image img: images){
					if(img.getUser_id() == user.getId()){
						user.getOurImages().add(img);
					}
				}
			}
		}catch(Exception e) {
			System.err.println("Failed to sync table users: " + e.getMessage());
		}
	}
}
