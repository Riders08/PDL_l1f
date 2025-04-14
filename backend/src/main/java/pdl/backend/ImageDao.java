package pdl.backend;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.util.Optional;
import javax.imageio.ImageIO;
import java.sql.Array;
import org.springframework.http.MediaType;
import org.springframework.context.annotation.Lazy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import pdl.backend.imageprocessing.HistogramProcessing;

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
  private ObjectMapper objectMapper = new ObjectMapper();

  public ImageDao() {
  }

  public void setTestMode(boolean testMode) {
    this.isTestMode = testMode;
  }

  public void init() {
    Optional<Users> user = userDao.retrieve(1);
    if (user.isPresent()) {
      Users Admin = user.get();
      if (Admin != null && Admin.getRole()) {
        File currentDir = new File("").getAbsoluteFile();
        File root = currentDir.getParentFile();
        File folder = new File(root, "images");
        // clearTable();
        create_all(folder, Admin);
        syncTable(folder);
      } else {
        System.err.println("Cet utilisateur n'a pas les droits!");
      }
    } else {
      System.err.println("Admin user not found");
    }
  }

  @Override
  public Optional<Image> retrieve(final long id) {
    try {
      String sql = "SELECT id, name, data, size, type, user_id, likes FROM " + TABLE_NAME + " WHERE id = ?";
      Image img = jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new Image(
          rs.getLong("id"),
          rs.getString("name"),
          rs.getBytes("data"),
          rs.getString("size"),
          MediaType.valueOf(rs.getString("type")),
          rs.getLong("user_id"),
          rs.getInt("likes")), id);
      return Optional.of(img);
    } catch (Exception e) {
      System.err.println("Failed to retrieve image: " + e.getMessage() + ", id was " + id);
      return Optional.empty();
    }
  }

  @Override
  public List<Image> retrieveAll() {
    try {
      String sql = "SELECT id, name, data, size, type, user_id, likes FROM " + TABLE_NAME;
      return jdbcTemplate.query(sql, (rs, rowNum) -> new Image(
          rs.getLong("id"),
          rs.getString("name"),
          rs.getBytes("data"),
          rs.getString("size"),
          MediaType.valueOf(rs.getString("type")),
          rs.getLong("user_id"),
          rs.getInt("likes")));
    } catch (Exception e) {
      System.err.println("Failed to retrieve all images: " + e.getMessage());
      return new ArrayList<>();
    }
  }

  @Override
  public void create(final Image img) {
    try {
      if (img.getName().endsWith(".png") || img.getName().endsWith(".jpg") || img.getName().endsWith(".jpeg")
          || img.getName().endsWith(".gif")) {
        if (isTestMode) {
          // Sauvegarde l'image dans un dossier de test au lieu de la BDD
          File testDir = new File(TEST_FOLDER);
          if (!testDir.exists()) {
            testDir.mkdirs();
          }
          File imageFile = new File(testDir, img.getName());
          Files.write(imageFile.toPath(), img.getData());
        } else {
          String sql_count = "SELECT COUNT(*) FROM " + TABLE_NAME + " WHERE name = ?";
          int count = jdbcTemplate.queryForObject(sql_count, Integer.class, img.getName());
          int[] hist2d = HistogramProcessing.HueAndSaturationHistogram(img.getData(), img.getName());
          int[] hist3d = HistogramProcessing.RGBHistogram(img.getData());

          String commentsJson = "[]";
          if (img.getComments() != null) {
            commentsJson = objectMapper.writeValueAsString(img.getComments());
          }
          if (count > 0) {
            String sql = "UPDATE " + TABLE_NAME
                + " SET data = ?, size = ?, type = ?, user_id = ?, likes = ?, comments = ?, histogram_2d = ?, histogram_3d = ? WHERE name = ?";
            jdbcTemplate.update(sql, img.getData(), img.getSize(), img.getType().toString(), img.getUser_id(),
                img.getLikes(), commentsJson, hist2d, hist3d, img.getName());
            // System.err.println("Image already exists in database");
          } else {
            String sql = "INSERT INTO " + TABLE_NAME
                + " (name, data, size, type, user_id, likes, comments, histogram_2d, histogram_3d) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            jdbcTemplate.update(sql, img.getName(), img.getData(), img.getSize(), img.getType().toString(),
                img.getUser_id(), img.getLikes(), commentsJson, hist2d, hist3d);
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
        if (fileName.endsWith(".png") || fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")
            || fileName.endsWith(".gif")) {
          byte[] fileContent;
          try {
            fileContent = Files.readAllBytes(file.toPath());
            BufferedImage bImage = ImageIO.read(file);
            String size = bImage.getWidth() + "x" + bImage.getHeight();
            // Image temporaire pour recuperer le type
            Image tempImage = new Image(-1, file.getName(), fileContent, size, MediaType.IMAGE_JPEG, user.getId(), 0);
            MediaType mediaType = tempImage.extractMediaType(file.getName());
            Image img = new Image(-1, file.getName(), fileContent, size, mediaType, user.getId(), 0);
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

  public void updateLikes(Image img) {
    String sql = "UPDATE " + TABLE_NAME + " SET likes = ? WHERE id = ?";
    jdbcTemplate.update(sql, img.getLikes(), img.getId());
  }

  public void updateComments(Image img) {
    try {
      String sql_select = "SELECT comments FROM " + TABLE_NAME + " WHERE id = ?";
      String existingCommentsJson = jdbcTemplate.queryForObject(sql_select, String.class, img.getId());
      ArrayList<String> existingComments = new ArrayList<>();
      if (existingCommentsJson != null && !existingCommentsJson.equals("[]")) {
        existingComments = objectMapper.readValue(existingCommentsJson, ArrayList.class);
      }
      existingComments.addAll(img.getComments());
      String updatedCommentsJson = objectMapper.writeValueAsString(existingComments);
      String sql_update = "UPDATE " + TABLE_NAME + " SET comments = ? WHERE id = ?";
      jdbcTemplate.update(sql_update, updatedCommentsJson, img.getId());
    } catch (JsonProcessingException e) {
      System.err.println("Erreur lors de la mise à jour des commentaires : " + e.getMessage());
    }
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
    } catch (Exception e) {
      System.err.println("Echec de la suppression de l'image => " + img.getName() + e.getMessage());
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

  public String[] getNClosest(Image img, int n, int PLACEHOLDER_FOR_HISTOGRAM_TYPE) {
    try {
      String[] closestImages = new String[n];
      if (PLACEHOLDER_FOR_HISTOGRAM_TYPE == 0) {
        String histogramString = arrayToString(img.getHisto3D());
        String sql = "SELECT name FROM " + TABLE_NAME + " WHERE id != ? ORDER BY histogram_3d <-> " + histogramString
            + " LIMIT ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("name"), img.getId(), n)
            .toArray(closestImages);
      } else if (PLACEHOLDER_FOR_HISTOGRAM_TYPE == 1) {
        String histogramString = arrayToString(img.getHisto2D());
        String sql = "SELECT name FROM " + TABLE_NAME + " WHERE id != ? ORDER BY histogram_2d <-> " + histogramString
            + " LIMIT ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("name"), img.getId(), n)
            .toArray(closestImages);
      } else {
        System.err.println("Invalid histogram type");
        return new String[0];
      }
    } catch (Exception e) {
      System.err.println("Failed to get closest images: " + e.getMessage());
      return new String[0];
    }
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

  private String arrayToString(int[] array) {
    if (array == null || array.length == 0) {
      return "'{}'"; // Empty array in PostgreSQL syntax
    }
    StringBuilder sb = new StringBuilder("'[");
    for (int i = 0; i < array.length; i++) {
      if (i > 0)
        sb.append(",");
      sb.append(array[i]);
    }
    sb.append("]'");
    return sb.toString();
  }
}
