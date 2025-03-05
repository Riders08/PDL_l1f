package pdl.backend;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

@Repository
public class ImageDao implements Dao<Image> {

  private final Map<Long, Image> images = new HashMap<>();

  public ImageDao() {
    File folder = new File("src/main/resources/images");
    System.out.println(folder.getAbsolutePath());
    create_all(folder);
  }

  @Override
  public Optional<Image> retrieve(final long id) {
    return Optional.ofNullable(images.get(id));
  }

  @Override
  public List<Image> retrieveAll() {
    return new ArrayList<Image>(images.values());
  }

  @Override
  public void create(final Image img) {
    images.put(img.getId(), img);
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
          Image img = new Image(file.getName(), fileContent);
          create(img);
        } catch (final IOException e) {
          System.err.println("image not found at " + imgFile.getPath());
        }
      }
    } else {
      System.err.println("---------------------\nERROR : files is null\n---------------------");
    }
  }

  @Override
  public void update(final Image img, final String[] params) {
    img.setName(Objects.requireNonNull(params[0], "Name cannot be null"));

    images.put(img.getId(), img);
  }

  @Override
  public void delete(final Image img) {
    images.remove(img.getId());
  }

  
}
