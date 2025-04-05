package pdl.backend;
import org.springframework.http.MediaType;

public class Image {
  private Long id;
  private String name;
  private byte[] data;
  private MediaType type;
  private String size;
  private Long user_id;

 
  public Image(final long id, final String name, final byte[] data, final String size, final MediaType type, final long user_id) {
    this.id = id;
    this.name = name;
    this.data = data;
    this.size = size;
    this.type = extractMediaType(name);
    this.user_id = user_id;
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
      case "gif":
        return MediaType.IMAGE_GIF;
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

  public String getSize() {
    return size;
  }

  public MediaType getType(){
    return type;
  }

  public int getWidth(){
    String[] taille = this.size.split("x");
    int width = Integer.parseInt(taille[0]);
    return width;
  }

  public int getHeight(){
    String[] taille = this.size.split("x");
    int height = Integer.parseInt(taille[1]);
    return height;
  }

  public long getUser_id(){
    return this.user_id;
  }

  public void setUser_id(long user_id){
    this.user_id = user_id;
  }

}
