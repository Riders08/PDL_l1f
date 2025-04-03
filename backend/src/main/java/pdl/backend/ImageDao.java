package pdl.backend;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.imageio.ImageIO;
import java.sql.Array;
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import jakarta.annotation.PostConstruct;
import pdl.backend.imageprocessing.HistogramProcessing;
//import pdl.backend.imageprocessing.HistogramMatching;


@Repository
public class ImageDao implements Dao<Image> {

  @Autowired
  private JdbcTemplate jdbcTemplate;
  static final String TABLE_NAME = "image_repository";
  private boolean isTestMode = false;
  private static final String TEST_FOLDER = "src/main/resources/images";

  @Autowired
  @Lazy
  private UsersDao userDao;
  public ImageDao() {
    
  }


  public void setTestMode(boolean testMode) {
    this.isTestMode = testMode;
  }

  @PostConstruct
  public void init() {
    System.out.println("appel Initiliasation imageDao");
    Optional<Users> user = userDao.retrieve(1);
    System.out.println(user.isPresent());
    System.out.println("appel 0");
    if(user.isPresent()){
      Users Admin = user.get();
      System.out.println("appel 1");
      if (Admin != null && Admin.getRole()) {
        File currentDir = new File("").getAbsoluteFile();
        File root = currentDir.getParentFile();
        File folder = new File(root, "images");
        System.out.println(folder.getAbsolutePath());
        System.out.println(folder.getAbsolutePath());
        //clearTable();
        System.out.println("appel 2");
        System.out.println(Admin.getRole());
        System.out.println(Admin.getUserName());
        create_all(folder, Admin);
        syncTable(folder);
        /*String sql = "SELECT histogram_2d FROM " + TABLE_NAME + " WHERE name = ?";
        int[][] hist2d = jdbcTemplate.queryForObject(sql, int[][].class, "projet.jpg");
        String[] best_match = HistogramMatching.Matching2dHistogram(hist2d, 5);
        for (String match : best_match) {
          System.out.println(match);
          }*/
        } else {
          System.err.println("Cet utilisateur n'a pas les droits!");
        }
      }else{
        System.err.println("Admin user not found");
        userDao.create(new Users(1, "admin", "admin", true, null));
      }
  }


  @Override
  public Optional<Image> retrieve(final long id) {
    try {
      String sql = "SELECT id, name, data, size, type, user_id FROM " + TABLE_NAME + " WHERE id = ?";
      Image img = jdbcTemplate.queryForObject(sql, (rs, rowNum) -> 
        new Image(
          rs.getLong("id"),
          rs.getString("name"),
          rs.getBytes("data"),
          rs.getString("size"),
          MediaType.valueOf(rs.getString("type")),
          rs.getLong("user_id")
        ), id);
      return Optional.of(img);
    } catch (Exception e) {
      System.err.println("Failed to retrieve image: " + e.getMessage() + ", id was " + id);
      return Optional.empty();
    }
  }

  @Override
  public List<Image> retrieveAll() {
    try {
      String sql = "SELECT id, name, data, size, type, user_id FROM " + TABLE_NAME;
      return jdbcTemplate.query(sql, (rs, rowNum) ->
          new Image(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getBytes("data"),
            rs.getString("size"),
            MediaType.valueOf(rs.getString("type")),
            rs.getLong("user_id")
          ));
    } catch (Exception e) {
      System.err.println("Failed to retrieve all images: " + e.getMessage());
      return new ArrayList<>();
    }
  }

  @Override
  public void create(final Image img) {
    try {
      if (img.getName().endsWith(".png") || img.getName().endsWith(".jpg") || img.getName().endsWith(".jpeg") || img.getName().endsWith(".gif")){
        if (isTestMode) {
          // Sauvegarde l'image dans un dossier de test au lieu de la BDD
          File testDir = new File(TEST_FOLDER);
          if (!testDir.exists()) {
              testDir.mkdirs();
          }
          File imageFile = new File(testDir, img.getName());
          Files.write(imageFile.toPath(), img.getData());
          System.out.println("Image sauvegardée dans le dossier de test : " + imageFile.getAbsolutePath());
        } else {
          String sql_count = "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE name = ?";
          int count = jdbcTemplate.queryForObject(sql_count, Integer.class, img.getName());
          int[][] hist2d = HistogramProcessing.HueAndSaturationHistogram(img.getData());
          int[][][] hist3d = HistogramProcessing.RGBHistogram(img.getData());
          if (count > 0) {
            String sql = "UPDATE " + TABLE_NAME + " SET data = ?, size = ?, type = ?, user_id = ?, histogram_2d = ?, histogram_3d = ? WHERE name = ?";
            jdbcTemplate.update(sql, img.getData(), img.getSize(), img.getType().toString(), img.getUser_id(), hist2d, hist3d, img.getName());
            //System.err.println("Image already exists in database");
          } else {
            String sql = "INSERT INTO " + TABLE_NAME + " (name, data, size, type, user_id, histogram_2d, histogram_3d) VALUES (?, ?, ?, ?, ?, ?, ?)";
            jdbcTemplate.update(sql, img.getName(), img.getData(), img.getSize(), img.getType().toString(), img.getUser_id(), hist2d, hist3d);
          }
        }
      }
    } catch (Exception e) {
      System.err.println("Failed to insert image: " + e.getMessage());
    }
    
  }

  public void create_all(File folder, Users user) {
    File[] files = folder.listFiles();
    if (files != null) {
      for (File file : files) {
        String fileName = file.getName().toLowerCase();
        if (fileName.endsWith(".png") || fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") || fileName.endsWith(".gif")){          
          byte[] fileContent;
          try {
          fileContent = Files.readAllBytes(file.toPath());
          BufferedImage bImage = ImageIO.read(file);
          String size = bImage.getWidth()+"x"+bImage.getHeight();
          // Image temporaire pour recuperer le type
          Image tempImage = new Image(-1, file.getName(), fileContent, size, MediaType.IMAGE_JPEG, user.getId());
          MediaType mediaType = tempImage.extractMediaType(file.getName());
          Image img = new Image(-1, file.getName(), fileContent, size, mediaType, user.getId());
          create(img);
          } catch (final IOException e) {
            System.err.println("image not found at " + file.getName());
          }
        }
      }
    }
  }

  @Override
public void update(final Image img, final String[] params) {
    String newName = Objects.requireNonNull(params[0], "Name cannot be null");
    String sql = "UPDATE " + TABLE_NAME + " SET name = ? WHERE name = ?";
    jdbcTemplate.update(sql, newName, img.getName());
}

  @Override
  public void delete(final Image img) {
    try {
      if (isTestMode) {
        File testImage = new File(TEST_FOLDER, img.getName());
        if (testImage.exists()) {
            testImage.delete();
            System.out.println("Image de test supprimée : " + testImage.getAbsolutePath());
        }
      } else {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE name = ?";
        jdbcTemplate.update(sql, img.getName());
      }
    } catch(Exception e){
      System.err.println("Echec de la suppression de l'image => "+img.getName() + e.getMessage());
    }
  }

  public void delete(final long id) {
    try {
      String sql = "DELETE FROM " + TABLE_NAME + " WHERE id = ?";
      jdbcTemplate.update(sql, id);
    } catch (Exception e) {
      System.err.println("Failed to delete image: " + e.getMessage());
    }
  }

  public void clearTable() {
    try {
      String sql = "TRUNCATE TABLE " + TABLE_NAME + " RESTART IDENTITY";
      jdbcTemplate.execute(sql);
    } catch (Exception e) {
        System.err.println("Failed to clear table: " + e.getMessage());
    }
  }

  public int[][][] getHisto3D(long id ){
    String sql_count = "SELECT histogram_3d FROM " + TABLE_NAME + " WHERE id = ?";
    int[][][] sql = jdbcTemplate.queryForObject(sql_count, (rs, rowNum) -> {
      Array array = rs.getArray(1);
      return (int[][][]) array.getArray();
    }, id);
    return sql;
  }
  
  public int[][] getHisto2D(long id) {
    String sql_count = "SELECT histogram_2d FROM " + TABLE_NAME + " WHERE id = ?";
    int[][] sql = jdbcTemplate.queryForObject(sql_count, (rs, rowNum) -> {
      Array array = rs.getArray(1);
      return (int[][]) array.getArray();
    }, id);
    return sql;
  }
   
  private void syncTable(File folder) {
    try {
      List<Image> images = retrieveAll();
      for (Image img : images) {
        File file = new File(folder, img.getName());
        if (!file.exists()) {
          Files.write(file.toPath(), img.getData());
          System.out.println("Image synchronisée : " + file.getAbsolutePath());
        }
      }
    } catch (Exception e) {
      System.err.println("Failed to sync table: " + e.getMessage());
    }
  }

}
