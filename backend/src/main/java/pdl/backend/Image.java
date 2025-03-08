package pdl.backend;

public class Image {
  private static long count = 0;

  private Long id;
  private String name;
  private byte[] data;
  private String size;
  private String type;


  public Image(final long id, final String name, final byte[] data, final String size, final String type) {
    this.id = id;
    this.name = name;
    this.data = data;
    this.size = size;
    this.type = type;
    count++;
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

  public String getType() {
    return type;
  }
}
