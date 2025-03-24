package pdl.backend.controllers;

import boofcv.struct.image.GrayU8;
import boofcv.struct.image.Planar;
import boofcv.io.image.ConvertBufferedImage;
import pdl.backend.imageprocessing.*;
import pdl.backend.Image;
import pdl.backend.ImageDao;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import boofcv.core.image.ConvertImage;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Optional;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
// J'ai décidé de raccourcir toutes ces importations d'annotation autant tous mettre
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@RestController
public class ImageController {

  @Autowired
  private ObjectMapper mapper;

  private final ImageDao imageDao;
  private boolean isTestMode = false;


  public ImageController(ImageDao imageDao) {
    this.imageDao = imageDao;
  }

  public void setTestMode(boolean isTestMode){
    this.isTestMode = isTestMode;
    this.imageDao.setTestMode(isTestMode);
  }

  public boolean isTestMode(){
    return this.isTestMode;
  }


  @RequestMapping(value = "/images/{id}", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImage(@PathVariable("id") long id) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent() && !image.get().getName().endsWith(".gif")) {
      return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(image.get().getData());
    }else if (image.isPresent() && image.get().getName().endsWith(".gif")){
      return ResponseEntity.ok().contentType(MediaType.IMAGE_GIF).body(image.get().getData());
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  } // curl -X GET "http://localhost:8181/images/1" --output image.jpg

  @RequestMapping(value = "/images/{id}", method = RequestMethod.DELETE)
  public ResponseEntity<?> deleteImage(@PathVariable("id") long id) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()) {
      Image imageToDelete= image.get();
      imageDao.delete(image.get());
      try {
        //BufferedImage bImage = ImageIO.read(new ByteArrayInputStream(imageToDelete.getData()));
        Path path_folder_img;
        if (isTestMode) {
            path_folder_img = Paths.get("src/main/resources/images").resolve(imageToDelete.getName());
        } else {
            path_folder_img = Paths.get("../images").resolve(imageToDelete.getName());
        }
        if (Files.exists(path_folder_img)) {
          Files.delete(path_folder_img);
        }
      } catch (IOException e) {
        e.printStackTrace();
        return new ResponseEntity<>("Error deleting file: " + e.getMessage(), HttpStatus.NOT_FOUND);
      }
      return new ResponseEntity<>("Image id=" + id + " deleted.", HttpStatus.OK);
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  }
   // curl -X DELETE "http://localhost:8181/images/1" 

  @RequestMapping(value = "/images", method = RequestMethod.POST)
  public ResponseEntity<?> addImage(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
    String contentType = file.getContentType();
    boolean isJpeg = contentType.equals(MediaType.IMAGE_JPEG.toString());
    boolean isPng = contentType.equals(MediaType.IMAGE_PNG.toString());
    boolean isGif = contentType.equals(MediaType.IMAGE_GIF_VALUE.toString());
    if (!isJpeg && !isPng && !isGif){
      return new ResponseEntity<>("Only JPEG, GIF and PNG file format supported", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    try {
      BufferedImage bImage = ImageIO.read(new ByteArrayInputStream(file.getBytes()));
      Path path_folder_img;
      if(isTestMode){
        path_folder_img = Paths.get("src/main/resources/images").resolve(file.getOriginalFilename());
      }else{
        path_folder_img = Paths.get("../images").resolve(file.getOriginalFilename());
        // Image temporaire pour recuperer le type
        Image tempImage = new Image(-1, file.getOriginalFilename(), file.getBytes(), bImage.getWidth()+"*"+bImage.getHeight(), MediaType.APPLICATION_OCTET_STREAM);
        MediaType mediaType = tempImage.extractMediaType(file.getName());
        imageDao.create(new Image(-1, file.getOriginalFilename(), file.getBytes(), bImage.getWidth()+"*"+bImage.getHeight(), mediaType));
      }
      Files.copy(file.getInputStream(), path_folder_img);
    } catch (IOException e) {
      return new ResponseEntity<>("Failure to read file", HttpStatus.NO_CONTENT);
    }
    return new ResponseEntity<>("Image uploaded", HttpStatus.CREATED);
  }

  @RequestMapping(value = "/images", method = RequestMethod.GET, produces = "application/json")
  @ResponseBody
  public ArrayNode getImageList() {
    List<Image> images = imageDao.retrieveAll();
    ArrayNode nodes = mapper.createArrayNode();
    for (Image image : images) {
      ObjectNode objectNode = mapper.createObjectNode();

      objectNode.put("id", image.getId());
      objectNode.put("name", image.getName());
      objectNode.put("type", image.getType().toString());
      try {
        objectNode.put("size", size_image(image));
      } catch (IOException e){
        objectNode.put("size" , "Error recuperation size");
      }
      nodes.add(objectNode);
    }
    return nodes;
  } // curl -X GET "http://localhost:8181/images" --output images.json

  public String size_image(Image img) throws IOException {
    try {
      byte[] imageData = img.getData();
      BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(imageData));
      GrayU8 grayImage = ConvertBufferedImage.convertFromSingle(bufferedImage, null, GrayU8.class);
      return grayImage.width + "x" + grayImage.height;
    } catch (IOException e) {
      return "error recuperation size of this image => " + img.getName();
    }
  }

  @RequestMapping(value = "/images/{id}/similar", method = RequestMethod.GET, produces = "application/json")
  public ResponseEntity<?> getSimilarImage(@PathVariable("id") long id , @RequestParam("number")int N, @RequestParam("descriptor") String DESCR) {
    List<Image> images = imageDao.retrieveAll();
    ArrayNode nodes = mapper.createArrayNode();
    String[] resultHisto =null;
    Image targetImage = null;
    for (Image image : images) {
      if (image.getId() == id) {
        targetImage = image;
        break;
      }
    }
    if (targetImage == null) {
      return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
    }
    if (DESCR.equals("3D")){
      int[][][] sql = imageDao.getHisto3D(targetImage.getId());
      resultHisto = HistogramMatching.Matching3dHistogram(sql,N);
      } else if (DESCR.equals("2D")){
        int[][] sql = imageDao.getHisto2D(targetImage.getId());
        resultHisto = HistogramMatching.Matching2dHistogram(sql, N); 
      } else {
        return new ResponseEntity<>("Erreur descriptor, bad request", HttpStatus.BAD_REQUEST);
      }
      for(String name : resultHisto){
        for(Image img : images){
          if( img.getName().equals(name)){
            ObjectNode objectNode = mapper.createObjectNode();
            objectNode.put("id", img.getId());
            objectNode.put("name", img.getName());
            objectNode.put("type", img.getType().toString());
            try {
              objectNode.put("size", size_image(img));
            } catch (IOException e) {
              objectNode.put("size", "Error recuperation size");
            }
            nodes.add(objectNode);
          }
        }
      } 
      return new ResponseEntity<>(nodes, HttpStatus.OK);
    }

    @RequestMapping(value = "/images/{id}/metadonnees", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<?> getMetadonnees(@PathVariable("id") long id) {

      ArrayNode nodes = mapper.createArrayNode();
      Optional<Image> image = imageDao.retrieve(id);

      ObjectNode objectNode = mapper.createObjectNode();
      objectNode.put("id", image.get().getId());
      objectNode.put("name", image.get().getName());
      objectNode.put("type", image.get().getType().toString());
      try {
        objectNode.put("size", size_image(image.get()));
      } catch (IOException e) {
        objectNode.put("size", "Error recuperation size");
      }
      nodes.add(objectNode);
      return new ResponseEntity<>(nodes, HttpStatus.OK);
    }

    public static Planar<GrayU8> ChargerImage(Image image,int num_band) {
      byte[] data = image.getData();
      Planar<GrayU8> planar = new Planar<>(GrayU8.class, image.getWidth(),image.getHeight(), num_band);
      int index = 0;
      for (int channel = 0; channel < 3; channel++) {
        GrayU8 gray = planar.getBand(channel);
        for (int i = 0; i < image.getWidth() * image.getHeight(); i++) {
          gray.data[i] = data[index + num_band];
        }
        index = num_band +1;
      }
      return planar;
    }

    @RequestMapping(value = "/images/{id}/griser", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<?> getGriserImage(@PathVariable("id") long id) {
      Optional<Image> image = imageDao.retrieve(id);
      if(image.isPresent()){
        Planar<GrayU8> input_image = ChargerImage(image.get(),3);
        System.out.println("EUH tu peux ARRETER STP");
        byte[] data_img_griser = Conversion.convertPlanarEnJPEG(input_image);
        System.out.println("EUH tu peux ARRETER STP");
        System.out.println("image ID = " + image.get().getId());
        System.out.println("image NAME = " + image.get().getName());
        System.out.println("image DATA = " + image.get().getData());
        System.out.println("image SIZE = " + image.get().getSize());
        System.out.println("image TYPE = " + image.get().getType());
        System.out.println("image grisé = " + data_img_griser);
        Image img_griser = new Image(image.get().getId(), image.get().getName(), data_img_griser, image.get().getSize(), image.get().getType());
        System.out.println("EUH tu peux ARRETER STP");
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(img_griser.getData());
      }
      return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
    }

    @RequestMapping(value = "/images/{id}/filter", method = RequestMethod.GET, produces = "image/jpeg")
    public ResponseEntity<?> getMeanFilterImage(@PathVariable("id") long id,@RequestParam("number")int N) {
      Optional<Image> image = imageDao.retrieve(id);
      if(image.isPresent()){
        Planar<GrayU8> input_image = ChargerImage(image.get(),3);
        Planar<GrayU8> output_image = new Planar<>(GrayU8.class, input_image.width, input_image.height, input_image.getNumBands());
        Convolution.meanFilterColor(input_image, output_image, N);
        byte[] data_img_griser = Conversion.convertPlanarEnJPEG(output_image);
        return new ResponseEntity<>(data_img_griser, HttpStatus.OK);
      }
      return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
    }
    // exemple d'appel = GET http://localhost:8181/images/{id}/filter?number=30
}


