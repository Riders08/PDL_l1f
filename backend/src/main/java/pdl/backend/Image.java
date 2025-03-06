package pdl.backend;
import org.springframework.http.MediaType;

public class Image {
  private static Long count = Long.valueOf(0);
  private Long id;
  private String name;
  private byte[] data;
  private MediaType type;

  public Image(final String name, final byte[] data) {
    id = count++;
    this.name = name;
    this.data = data;
    this.type = extractMediaType(name);
  }

  private MediaType extractMediaType(String element) {
    String type = element.substring(element.lastIndexOf('.') + 1).toLowerCase();
    
    switch (type) {
      case "jpg":
        return MediaType.IMAGE_JPEG;
      case "jpeg":
        return MediaType.IMAGE_JPEG;
      case "png":
        return MediaType.IMAGE_PNG;
      default:
        return MediaType.APPLICATION_OCTET_STREAM;
    }
  }

  public long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public void setName(final String name) {
    this.name = name;
  }

  public byte[] getData() {
    return data;
  }
  public MediaType getType(){
    return type;
  }
}
