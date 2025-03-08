package pdl.backend.controllers;

import pdl.backend.Image;
import pdl.backend.imageprocessing.Convolution;
import pdl.backend.ImageDao;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
//Convolution importation nécessaire
import boofcv.struct.image.GrayS16;
import boofcv.struct.image.GrayU8;
import boofcv.io.image.ConvertBufferedImage;
import java.io.ByteArrayInputStream;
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
  }


  @RequestMapping(value = "/images/{id}", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImage(@PathVariable("id") long id) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()) {
      return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(image.get().getData());
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  }

  @RequestMapping(value = "/images/{id}", method = RequestMethod.DELETE)
  public ResponseEntity<?> deleteImage(@PathVariable("id") long id) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()) {
      Image imageToDelete= image.get();
      imageDao.delete(image.get());
      try {
        BufferedImage bImage = ImageIO.read(new ByteArrayInputStream(imageToDelete.getData()));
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
          return new ResponseEntity<>("Error deleting file: " + e.getMessage(), HttpStatus.NOT_FOUND);
      }
      return new ResponseEntity<>("Image id=" + id + " deleted.", HttpStatus.OK);
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  }

  @RequestMapping(value = "/images", method = RequestMethod.POST)
  public ResponseEntity<?> addImage(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
    String contentType = file.getContentType();
    boolean isJpeg = contentType.equals(MediaType.IMAGE_JPEG.toString());
    boolean isPng = contentType.equals(MediaType.IMAGE_PNG.toString());
    if (!isJpeg && !isPng){
      return new ResponseEntity<>("Only JPEG and PNG file format supported", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    try {
      BufferedImage bImage = ImageIO.read(new ByteArrayInputStream(file.getBytes()));
      Path path_folder_img;
      if(isTestMode){
        path_folder_img = Paths.get("src/main/resources/images").resolve(file.getOriginalFilename());
      }else{
        path_folder_img = Paths.get("../images").resolve(file.getOriginalFilename());
        imageDao.create(new Image(-1, file.getOriginalFilename(), file.getBytes(), bImage.getWidth()+"*"+bImage.getHeight(), file.getContentType()));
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
      nodes.add(objectNode);
    }
    return nodes;
  }
}