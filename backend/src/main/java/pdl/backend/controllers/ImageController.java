package pdl.backend.controllers;

import pdl.backend.imageprocessing.Convolution;
import pdl.backend.imageprocessing.GrayLevelProcessing;
import pdl.backend.Image;
import pdl.backend.ImageDao;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
//Convolution importation nécessaire
import boofcv.alg.color.ColorHsv;
import boofcv.core.image.ConvertImage;
import boofcv.io.image.UtilImageIO;
import boofcv.struct.image.GrayS16;
import boofcv.struct.image.GrayU8;
import boofcv.io.image.ConvertBufferedImage;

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

  @Autowired
  public ImageController(ImageDao imageDao) {
    this.imageDao = imageDao;
  }

  @RequestMapping(value = "/images/{id}", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImage(@PathVariable("id") long id) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()) {
      return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(image.get().getData());
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  } // curl -X GET "http://localhost:8181/images/1" --output image.jpg

  @RequestMapping(value = "/images/{id}", method = RequestMethod.DELETE)
  public ResponseEntity<?> deleteImage(@PathVariable("id") long id) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()) {
      imageDao.delete(image.get());
      return new ResponseEntity<>("Image id=" + id + " deleted.", HttpStatus.OK);
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  }
   // curl -X DELETE "http://localhost:8181/images/1" 

  @RequestMapping(value = "/images", method = RequestMethod.POST)
  public ResponseEntity<?> addImage(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
    String contentType = file.getContentType();
    if (!contentType.equals(MediaType.IMAGE_JPEG.toString()) &&
        !contentType.equals(MediaType.IMAGE_PNG_VALUE)) {
        return new ResponseEntity<>("Only JPEG | JPG | PNG file formats are supported.", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }// curl -X POST -F "file=@src/main/resources/images/mmmh.jpg" "http://localhost:8181/images"

    try {
      imageDao.create(new Image(file.getOriginalFilename(), file.getBytes()));
    } catch (IOException e) {
      return new ResponseEntity<>("Failure to read file", HttpStatus.NO_CONTENT);
    }
    return ResponseEntity.status(HttpStatus.CREATED).body("Image uploaded successfully.");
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

  @RequestMapping(value = "/images/{id}/apply-convolution", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> applyConvolution(@PathVariable("id") long id) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()) {
      try {
        byte[] imageData = image.get().getData();
        BufferedImage bufferedImage = ImageIO.read(new ByteArrayInputStream(imageData));
        GrayU8 grayImage = ConvertBufferedImage.convertFromSingle(bufferedImage, null, GrayU8.class);
        GrayS16 outputImage = new GrayS16(grayImage.width, grayImage.height);
        int[][] kernel = {
          {-1, 0, 1},
          {-2, 0, 2},
          {-1, 0, 1}
        };
        Convolution.convolution(grayImage, outputImage, kernel);
        BufferedImage outputBufferedImage = ConvertBufferedImage.convertTo(outputImage, null);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(outputBufferedImage, "jpg", baos);          
        byte[] resultImageData = baos.toByteArray();
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(resultImageData);
      } catch (IOException e) {
        return new ResponseEntity<>("Error processing the image", HttpStatus.INTERNAL_SERVER_ERROR);
      }
    }
    return new ResponseEntity<>("Image not found", HttpStatus.NOT_FOUND);
  } 
}
