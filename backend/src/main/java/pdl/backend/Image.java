package pdl.backend;
import org.springframework.http.MediaType;

public class Image {
  private static long count = 0;

  private Long id;
  private String name;
  private byte[] data;
  private MediaType type;
  private String size;


  public Image(final long id, final String name, final byte[] data, final String size, final MediaType type) {
    this.id = id;
    this.name = name;
    this.data = data;
    this.size = size;
    this.type = extractMediaType(name);
    count++;
  }

  public MediaType extractMediaType(String element) {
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

  public long getCount(){
    return count;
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

  public String getSize() {
    return size;
  }

  public MediaType getType(){
    return type;
  }
}
