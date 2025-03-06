package pdl.backend;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;


@Repository
public class ImageDao implements Dao<Image> {

  @Autowired
  private JdbcTemplate jdbcTemplate;

  private final Map<Long, Image> images = new HashMap<>();
  public ImageDao() {
    
  }

  @PostConstruct
  public void init() {
    File folder = new File("src/main/resources/images");
    System.out.println(folder.getAbsolutePath());
    clearTable();
    create_all(folder);
  }

  @Override
  public Optional<Image> retrieve(final long id) {
    try {
      String get_image_name = "SELECT name FROM image_repository WHERE id = ?";
      String get_image_data = "SELECT data FROM image_repository WHERE id = ?";
      String name = jdbcTemplate.queryForObject(get_image_name, String.class, id);
      byte[] data = jdbcTemplate.queryForObject(get_image_data, byte[].class, id);
      Image img = new Image(name, data);
      return Optional.of(img);
    } catch (Exception e) {
      System.err.println("Failed to retrieve image: " + e.getMessage());
      return Optional.empty();
    }
  }

  @Override
  public List<Image> retrieveAll() {
    return new ArrayList<Image>(images.values());
  }

  @Override
  public void create(final Image img) {
    try {
      String sql = "INSERT INTO image_repository (name, data, size, type) VALUES (?, ?, ?, ?)";
      jdbcTemplate.update(sql, img.getName(), img.getData(), img.getSize(), img.getType());
    } catch (Exception e) {
      System.err.println("Failed to insert image: " + e.getMessage());
    }
    
  }

  public void create_all(File folder) {
    File[] files = folder.listFiles();
    if (files != null) {
      for (File file : files) {
        ClassPathResource imgFile = new ClassPathResource("/images/"+file.getName());
        //System.out.println(file.getAbsolutePath());
        byte[] fileContent;
        try {
          fileContent = Files.readAllBytes(imgFile.getFile().toPath());
          Image img = new Image(file.getName(), fileContent, getImageDimensions(fileContent), "image/jpeg");
          create(img);
        } catch (final IOException e) {
          System.err.println("image not found at " + imgFile.getPath());
        }
      }
    } else {
      System.err.println("---------------------\nERROR : files is null\n---------------------");
    }
  }

  private String getImageDimensions(byte[] imageData) {
    try {
        BufferedImage Image = ImageIO.read(new ByteArrayInputStream(imageData));
        return (Image.getWidth()) + "*" + (Image.getHeight());
    } catch (IOException e) {
        System.err.println("Failed to read image dimensions: " + e.getMessage());
        return "NaN";
    }
  }

  @Override
  public void update(final Image img, final String[] params) {
    img.setName(Objects.requireNonNull(params[0], "Name cannot be null"));

    images.put(img.getId(), img);
  }

  @Override
  public void delete(final Image img) {
    try {
      String sql = "DELETE FROM image_repository WHERE id = ?";
      jdbcTemplate.update(sql, img.getId());
    } catch (Exception e) {
      System.err.println("Failed to delete image: " + e.getMessage());
    }
  }

  public void clearTable() {
    try {
      String sql = "TRUNCATE TABLE image_repository";
      jdbcTemplate.execute(sql);
    } catch (Exception e) {
        System.err.println("Failed to clear table: " + e.getMessage());
    }
  }

  
}
