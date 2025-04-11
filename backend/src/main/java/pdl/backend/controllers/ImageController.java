package pdl.backend.controllers;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import javax.imageio.ImageIO;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.autoconfigure.observation.ObservationProperties.Http;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
// J'ai décidé de raccourcir toutes ces importations d'annotation autant tous mettre
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import boofcv.alg.color.ColorHsv;
import boofcv.io.image.ConvertBufferedImage;
import boofcv.struct.image.GrayF32;
import boofcv.struct.image.GrayU8;
import boofcv.struct.image.Planar;
import pdl.backend.Image;
import pdl.backend.ImageDao;
import pdl.backend.Users;
import pdl.backend.UsersDao;
import pdl.backend.imageprocessing.Conversion;
import pdl.backend.imageprocessing.Convolution;
import pdl.backend.imageprocessing.GrayLevelProcessing;
import pdl.backend.imageprocessing.HistogramMatching;


@RestController

public class ImageController {

  @Autowired
  private ObjectMapper mapper;
  private final ImageDao imageDao;
  private final UsersDao usersDao;
  private boolean isTestMode = false;


  public ImageController(ImageDao imageDao, UsersDao usersDao) {
    this.imageDao = imageDao;
    this.usersDao = usersDao;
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
  public ResponseEntity<?> deleteImage(@PathVariable("id") long id, HttpSession session) {
    Users actuelUser = (Users) session.getAttribute("actuelUser");
    if (actuelUser == null){
      return new ResponseEntity<>("Vous devez être connecté pour pouvoir delete une image", HttpStatus.UNAUTHORIZED);
    }
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()) {
      Image imageToDelete= image.get();
      if (imageToDelete.getUser_id() == actuelUser.getId()){
        imageDao.delete(image.get());
        actuelUser.DeleteImagesLikes(imageToDelete);
        actuelUser.DeleteOur_Images(imageToDelete);
        try {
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
      } else {
        return new ResponseEntity<>("Vous ne pouvez pas supprimer une image que vous n'avez pas upload vous même", HttpStatus.NOT_ACCEPTABLE);
      }
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  }
   // curl -X DELETE "http://localhost:8181/images/1" 

  
   @RequestMapping(value = "/images/{id}/like", method = RequestMethod.POST)
   public ResponseEntity<?> Likes(@PathVariable("id") Long id, HttpSession session) {
    Users actuelUser = (Users) session.getAttribute("actuelUser");
    if (actuelUser == null){
      return new ResponseEntity<>("Vous devez être connecté pour pouvoir likes une image\n", HttpStatus.UNAUTHORIZED);
    }
    Optional<Image> image = imageDao.retrieve(id);
    if(image.isPresent()){
      Image img = image.get(); 
      boolean isLiked = actuelUser.getImagesLikes().stream().anyMatch(img_like -> img_like.getId() == img.getId());
      if (isLiked){
          img.removeLikes();
          actuelUser.DeleteImagesLikes(img);
          imageDao.updateLikes(img);
          usersDao.updateLikesInDB(actuelUser);
          return new ResponseEntity<>("Dislikes upload\n",HttpStatus.OK);
      }
      img.addLikes();
      actuelUser.AddImagesLikes(img);
      imageDao.updateLikes(img);;
      usersDao.updateLikesInDB(actuelUser);
      return new ResponseEntity<>("Likes upload\n",HttpStatus.OK);
    }
    return new ResponseEntity<>("Image introuvable\n",HttpStatus.NOT_FOUND);
  } // curl -X POST http://localhost:8181/images/28/like -b cookies.txt

  @RequestMapping(value = "/images/{id}/comments", method = RequestMethod.POST)
   public ResponseEntity<?> Comments(@PathVariable("id") Long id,@RequestParam("comment")String comment, HttpSession session) {
    Users actuelUser = (Users) session.getAttribute("actuelUser");
    if (actuelUser == null){
      return new ResponseEntity<>("Vous devez être connecté pour pouvoir laisser un commentaire\n", HttpStatus.UNAUTHORIZED);
    }
    Optional<Image> image = imageDao.retrieve(id);
    if(image.isPresent()){
      Image img = image.get(); 
      img.addComment(comment);
      actuelUser.setOur_Comments(comment);
      imageDao.updateComments(img);
      usersDao.updateCommentsInDB(actuelUser);
      return new ResponseEntity<>("Comment upload\n",HttpStatus.OK);
    }
    return new ResponseEntity<>("Image introuvable\n",HttpStatus.NOT_FOUND);
  }

  @RequestMapping(value = "/images", method = RequestMethod.POST)
  public ResponseEntity<?> addImage(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes, HttpSession session) {
    Users actuelUser = (Users) session.getAttribute("actuelUser");
    if (actuelUser == null){
      return new ResponseEntity<>("Vous devez être connecté pour pouvoir upload une image", HttpStatus.UNAUTHORIZED);
    }
    String contentType = file.getContentType();
    if (contentType != null){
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
          Image tempImage = new Image(-1, file.getOriginalFilename(), file.getBytes(), bImage.getWidth()+"*"+bImage.getHeight(), MediaType.APPLICATION_OCTET_STREAM,1,0);
          MediaType mediaType = tempImage.extractMediaType(file.getName());
          imageDao.create(new Image(-1, file.getOriginalFilename(), file.getBytes(), bImage.getWidth()+"*"+bImage.getHeight(), mediaType,actuelUser.getId(),0));
        }
        Files.copy(file.getInputStream(), path_folder_img);
      } catch (IOException e) {
        return new ResponseEntity<>("Failure to read file", HttpStatus.NO_CONTENT);
      }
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
      if (image.isPresent()){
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
        return new ResponseEntity<>(nodes,HttpStatus.OK);
      }
      return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
    }
  
  // APPLICATION DIRECTE SUR L'IMAGE
  @RequestMapping(value = "/images/{id}/griser", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getGriserImage(@PathVariable("id") long id) {
    Optional<Image> image = imageDao.retrieve(id);
    if(image.isPresent()){
      Planar<GrayU8> input_image = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")){
        try{
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);

          Planar<GrayU8> output_image = new Planar<>(GrayU8.class, input_image_png.width, input_image_png.height, input_image_png.getNumBands());
          Convolution.Griser(input_image_png, output_image);
          byte[] data_img_griser = Conversion.convertRGBEnJPEG(output_image);
          return new ResponseEntity<>(data_img_griser,HttpStatus.OK);
        } catch(IOException e){
          return new ResponseEntity<>(e,HttpStatus.NOT_ACCEPTABLE);
        }
      }else{
        Planar<GrayU8> output_image = new Planar<>(GrayU8.class, input_image.width, input_image.height, input_image.getNumBands());
        Convolution.Griser(input_image, output_image);
        byte[] data_img_griser = Conversion.convertRGBEnJPEG(output_image);
        return new ResponseEntity<>(data_img_griser,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/griser
  
  @RequestMapping(value = "/images/{id}/negatif", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getNegatifImage(@PathVariable("id") long id) {
    Optional<Image> image = imageDao.retrieve(id);
    if(image.isPresent()){
      Planar<GrayU8> input_image = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")){
        try{
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          Planar<GrayU8> output_image = new Planar<>(GrayU8.class, input_image_png.width, input_image_png.height, input_image_png.getNumBands());
          int numBands = input_image_png.getNumBands();
          if(numBands == 3){
            GrayLevelProcessing.modification_negatif_color(input_image_png,output_image);
          } else{
            GrayLevelProcessing.modification_negatif(input_image_png.getBand(0),output_image.getBand(0));
          }
          byte[] data_img_negatif = Conversion.convertRGBEnJPEG(output_image);
          return new ResponseEntity<>(data_img_negatif,HttpStatus.OK);
        } catch(IOException e){
          return new ResponseEntity<>(e,HttpStatus.NOT_ACCEPTABLE);
        }
      }else{
        Planar<GrayU8> output_image = new Planar<>(GrayU8.class, input_image.width, input_image.height, input_image.getNumBands());
        int numBands = input_image.getNumBands();
          if(numBands == 3){
            GrayLevelProcessing.modification_negatif_color(input_image,output_image);
          } else{
            GrayLevelProcessing.modification_negatif(input_image.getBand(0),output_image.getBand(0));
          }
        byte[] data_img_negatif = Conversion.convertRGBEnJPEG(output_image);
        return new ResponseEntity<>(data_img_negatif,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/negatif

  @RequestMapping(value = "/images/{id}/ancien", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getFilterAncienImage(@PathVariable("id") long id) {
    Optional<Image> image = imageDao.retrieve(id);
    if(image.isPresent()){
      Planar<GrayU8> input_image = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")){
        try{          
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          Planar<GrayU8> output_image = new Planar<>(GrayU8.class, input_image_png.width, input_image_png.height, input_image_png.getNumBands());
          GrayLevelProcessing.filter_ancien(input_image_png, output_image);;
          byte[] data_img_ancien = Conversion.convertRGBEnJPEG(output_image);
          return new ResponseEntity<>(data_img_ancien,HttpStatus.OK);
        } catch(IOException e){
          return new ResponseEntity<>(e,HttpStatus.NOT_ACCEPTABLE);
        }
      }else{
        Planar<GrayU8> output_image = new Planar<>(GrayU8.class, input_image.width, input_image.height, input_image.getNumBands());
        GrayLevelProcessing.filter_ancien(input_image,output_image);
        byte[] data_img_ancien = Conversion.convertRGBEnJPEG(output_image);
        return new ResponseEntity<>(data_img_ancien,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/ancien

  @RequestMapping(value = "/images/{id}/ext", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getExtensionImage(@PathVariable("id") long id) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()){
      Planar<GrayU8> input = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")){
        try{
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          if (input_image_png.getNumBands() == 3){
            GrayLevelProcessing.extension_image_color(input_image_png);
          }else{
            GrayLevelProcessing.extension_image_optimal(input_image_png.getBand(0));
          }
          byte[] data_image_extension = Conversion.convertRGBEnJPEG(input_image_png);
          return new ResponseEntity<>(data_image_extension,HttpStatus.OK);
        } catch(IOException e){
          return new ResponseEntity<>(e,HttpStatus.NOT_ACCEPTABLE);
        }
      }else{
        if (input.getNumBands() == 3){
          GrayLevelProcessing.extension_image_color(input);
        }else{
          GrayLevelProcessing.extension_image_optimal(input.getBand(0));
        }

        byte[] data_image_extension = Conversion.convertRGBEnJPEG(input);
        return new ResponseEntity<>(data_image_extension,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("Image => " + id + " non trouvée", HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/ext

  //APPLICATION A CHOIX SUR L'IMAGE
  @RequestMapping(value = "/images/{id}/pixel", method=RequestMethod.GET , produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImage_Pixel(@PathVariable("id")long id, @RequestParam("number") int number){
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()){
      Planar<GrayU8> input = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")) {
        try {
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          int numBands = input_image_png.getNumBands();
          Planar<GrayU8> output = new Planar<>(GrayU8.class, input_image_png.width,input_image_png.height, numBands);
          if (numBands == 3) {
            Convolution.pixeliserImageColor(input_image_png, output, number);
          } else {
            Convolution.pixeliserImage(input_image_png.getBand(0), output.getBand(0), number);
          }
          byte[] data_sobel = Conversion.convertRGBEnJPEG(output);
          return new ResponseEntity<>(data_sobel, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(e, HttpStatus.NOT_FOUND);
        }
      }else{
        int numBands = input.getNumBands();
        Planar<GrayU8> output = new Planar<>(GrayU8.class, input.width,input.height, numBands);
        if (numBands == 3) {
          Convolution.pixeliserImageColor(input, output, number);
        } else {
          Convolution.pixeliserImage(input.getBand(0),output.getBand(0),number);
        }
        byte[] data_sobel = Conversion.convertRGBEnJPEG(output);
        return new ResponseEntity<>(data_sobel,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("L'image " + id + " n'as pas été trouvé!" ,HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/pixel?number=30

  @RequestMapping(value = "/images/{id}/contraste", method=RequestMethod.GET , produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImageModifContraste(@PathVariable("id")long id, @RequestParam("alpha") int alpha, @RequestParam("beta") int beta){
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()){
      Planar<GrayU8> input = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")) {
        try {
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          int numBands = input_image_png.getNumBands();
          Planar<GrayU8> output = new Planar<>(GrayU8.class, input_image_png.width,input_image_png.height, numBands);
          if (numBands == 3) {
            Convolution.ContrasteColor(input_image_png, output, alpha, beta);
          } else {
            Convolution.Contraste(input_image_png.getBand(0), output.getBand(0), alpha, beta);
          }
          byte[] data_sobel = Conversion.convertRGBEnJPEG(output);
          return new ResponseEntity<>(data_sobel, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(e, HttpStatus.NOT_FOUND);
        }
      }else{
        int numBands = input.getNumBands();
        Planar<GrayU8> output = new Planar<>(GrayU8.class, input.width,input.height, numBands);
        if (numBands == 3) {
          Convolution.ContrasteColor(input, output, alpha, beta);
        } else {
          Convolution.Contraste(input.getBand(0),output.getBand(0),alpha,beta);
        }
        byte[] data_sobel = Conversion.convertRGBEnJPEG(output);
        return new ResponseEntity<>(data_sobel,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("L'image " + id + " n'as pas été trouvé!" ,HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/contraste?alpha=1&beta=0  alpha reco = > 0 & beta reco = -50 à 50

  @RequestMapping(value = "/images/{id}/filter", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getMeanFilterImage(@PathVariable("id") long id, @RequestParam("number") int N) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()) {
      Planar<GrayU8> input_image = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")){
        try{
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          Planar<GrayU8> output_image = new Planar<>(GrayU8.class, input_image_png.width, input_image_png.height, input_image_png.getNumBands());
          int numBands = input_image_png.getNumBands();
          if(numBands == 3){
            Convolution.meanFilterColor(input_image_png, output_image, N);
          } else{
            Convolution.meanFilter(input_image_png.getBand(0),output_image.getBand(0),N);
          }
          byte[] data_img_filter = Conversion.convertRGBEnJPEG(output_image);
          return new ResponseEntity<>(data_img_filter, HttpStatus.OK);
        } catch(IOException e){
          return new ResponseEntity<>(e,HttpStatus.NOT_ACCEPTABLE);
        }
      }else{
        int numBands = input_image.getNumBands();
        Planar<GrayU8> output_image = new Planar<>(GrayU8.class, input_image.width, input_image.height, numBands);
        if(numBands == 3){
          Convolution.meanFilterColor(input_image, output_image, N);
        } else{
          Convolution.meanFilter(input_image.getBand(0),output_image.getBand(0),N);
        }
        byte[] data_img_filter = Conversion.convertRGBEnJPEG(output_image);
        return new ResponseEntity<>(data_img_filter, HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("Image id=" + id + " non trouvée.", HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/filter?number=30

  @RequestMapping(value = "/images/{id}/miroir={sens}", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getMiroirImage(@PathVariable("id") long id, @PathVariable("sens") String sens) {
    boolean isHorizontal;
    if(sens.equals("horizontal")){
      isHorizontal = true;
    }else if (sens.equals("vertical")){
      isHorizontal = false;
    }else{
      return new ResponseEntity<>("L'argument sens donnée est incorrect, rappel => sens = horizontal || vertical", HttpStatus.BAD_REQUEST);
    }
    Optional<Image> image = imageDao.retrieve(id);
    if(image.isPresent()){
      Planar<GrayU8> input_image = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")){
        try{
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          Planar<GrayU8> output_image = new Planar<>(GrayU8.class, input_image_png.width, input_image_png.height, input_image_png.getNumBands());
          int numBands = input_image_png.getNumBands();
          if(numBands == 3){
            GrayLevelProcessing.miroir_effect_color(input_image_png, output_image, isHorizontal);;
          } else{
            GrayLevelProcessing.miroir_effect(input_image_png.getBand(0), output_image.getBand(0), isHorizontal);;
          }
          byte[] data_img_miroir = Conversion.convertRGBEnJPEG(output_image);
          return new ResponseEntity<>(data_img_miroir,HttpStatus.OK);
        } catch(IOException e){
          return new ResponseEntity<>(e,HttpStatus.NOT_ACCEPTABLE);
        }
      }else{
        Planar<GrayU8> output_image = new Planar<>(GrayU8.class, input_image.width, input_image.height, input_image.getNumBands());
        int numBands = input_image.getNumBands();
          if(numBands == 3){
            GrayLevelProcessing.miroir_effect_color(input_image, output_image, isHorizontal);;
          } else{
            GrayLevelProcessing.miroir_effect(input_image.getBand(0), output_image.getBand(0), isHorizontal);;
          }
        byte[] data_img_negatif = Conversion.convertRGBEnJPEG(output_image);
        return new ResponseEntity<>(data_img_negatif,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("Image id=" + id + " not found.", HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/miroir={sens}

  @RequestMapping(value = "/images/{id}/rotate", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getRotateImage(@PathVariable("id") long id, @RequestParam("degres") double degres) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()) {
      Planar<GrayU8> input_image = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")){
        try{
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          Planar<GrayU8> output = GrayLevelProcessing.rotateImage(input_image_png, degres);
          byte[] data_img_rotate = Conversion.convertRGBEnJPEG(output);
          return new ResponseEntity<>(data_img_rotate, HttpStatus.OK);
        } catch(IOException e){
          return new ResponseEntity<>(e,HttpStatus.NOT_ACCEPTABLE);
        }
      }else{
        Planar<GrayU8> output = GrayLevelProcessing.rotateImage(input_image,degres);
        byte[] data_img_rotate = Conversion.convertRGBEnJPEG(output);
        return new ResponseEntity<>(data_img_rotate, HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("Image id=" + id + " non trouvée.", HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/rotate?number=90

  @RequestMapping(value = "/images/{id}/recadrer", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getRecadrerImage(@PathVariable("id") long id,@RequestParam("x") int x,@RequestParam("y") int y,@RequestParam("width") int width,@RequestParam("height") int height) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()) {
      try {
        Image original = image.get();
        Planar<GrayU8> input_image;
        String[] recup = original.getName().split("\\.");
        String extension = recup[1];
        if (extension.equals("png")) {
          byte[] data_jpg = Conversion.convertPNGToJPEG(original.getData());
          Image converted = new Image(original.getId(), original.getName(), data_jpg, original.getSize(), original.getType(), original.getUser_id(), image.get().getLikes());
          input_image = Conversion.ChargerImage(converted);
        } else {
          input_image = Conversion.ChargerImage(original);
        }
        Planar<GrayU8> RecadrerImage = Conversion.RecadrerImage(input_image, x, y, width, height);
        byte[] data_img_crop = Conversion.convertRGBEnJPEG(RecadrerImage);
        return new ResponseEntity<>(data_img_crop, HttpStatus.OK);

      } catch (IOException e) {
        return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
      }
    }
    return new ResponseEntity<>("Image id=" + id + " non trouvée.", HttpStatus.NOT_FOUND);
  }

  @RequestMapping(value = "/images/{id}/modif_lum", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getModificationLuminosity(@PathVariable("id") long id, @RequestParam("number") int N) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()){
      Planar<GrayU8> input = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")){
        try{
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          if(input_image_png.getNumBands() == 3){
            GrayLevelProcessing.modification_luminosity_color(input_image_png, N);
          }else{
            GrayLevelProcessing.modification_luminosity(input_image_png.getBand(0), N);
          }
          byte[] img_modif_lum = Conversion.convertRGBEnJPEG(input_image_png);
          return new ResponseEntity<>(img_modif_lum,HttpStatus.OK);
        } catch(IOException e){
          return new ResponseEntity<>(e,HttpStatus.NOT_FOUND);
        }
      }else{
        if(input.getNumBands() == 3){
          GrayLevelProcessing.modification_luminosity_color(input, N);
        }else{
          GrayLevelProcessing.modification_luminosity(input.getBand(0), N);
        }
        byte[] img_modif_lum = Conversion.convertRGBEnJPEG(input);
        return new ResponseEntity<>(img_modif_lum,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("Image => " + id + " is not found !", HttpStatus.NOT_FOUND );
  } // exemple d'appel = GET http://localhost:8181/images/{id}/modif_lum?number=30

  @RequestMapping(value = "/images/{id}/hsv", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImageTeinteHSV(@PathVariable("id") long id, @RequestParam("teinte") int teinte, @RequestParam("saturation") float saturation, @RequestParam("valeur") float valeur) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()){
      Planar<GrayF32> input ;
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")) {
        try {
          input = Conversion.convertHSV(image.get());
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayF32> input_image_png = Conversion.convertHSV(image_png_to_jpg);
          int numBands = input_image_png.getNumBands();
          Planar<GrayF32> output = new Planar<>(GrayF32.class, input_image_png.width,input_image_png.height, numBands);
          GrayLevelProcessing.filter_HSV(input, output, teinte, saturation, valeur);
          ColorHsv.hsvToRgb(output,output);
          byte[] img_HSV = Conversion.convertHSVEnJPEG(output,extension);
          return new ResponseEntity<>(img_HSV,HttpStatus.OK);
        } catch (IOException e) {
          return new ResponseEntity<>(e, HttpStatus.NOT_FOUND);
        }
      }else{
        input = Conversion.convertHSV(image.get());
        int numBands = input.getNumBands();
        Planar<GrayF32> output = new Planar<>(GrayF32.class, input.width,input.height, numBands);
        GrayLevelProcessing.filter_HSV(input, output, teinte, saturation, valeur);
        ColorHsv.hsvToRgb(output,output);
        byte[] img_HSV = Conversion.convertHSVEnJPEG(output,extension);
        return new ResponseEntity<>(img_HSV,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("Image => " + id + " is not found !", HttpStatus.NOT_FOUND );
  } // exemple d'appel = GET http://localhost:8181/images/{id}/hsv?number=200

  @RequestMapping(value = "/images/{id}/rgb", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImageTeinteRGB(@PathVariable("id") long id, @RequestParam("red") int red, @RequestParam("green") int green, @RequestParam("blue") int blue) {
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()){
      Planar<GrayU8> input = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")) {
        try {
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          int numBands = input_image_png.getNumBands();
          Planar<GrayU8> output = new Planar<>(GrayU8.class, input_image_png.width,input_image_png.height, numBands);
          GrayLevelProcessing.filter_rgb(input, output, red, green, blue);
          byte[] img_RGB = Conversion.convertRGBEnJPEG(output);
          return new ResponseEntity<>(img_RGB,HttpStatus.OK);
        } catch (IOException e) {
          return new ResponseEntity<>(e, HttpStatus.NOT_FOUND);
        }
      }else{
        int numBands = input.getNumBands();
        Planar<GrayU8> output = new Planar<>(GrayU8.class, input.width,input.height, numBands);
        GrayLevelProcessing.filter_rgb(input, output, red, green, blue);
        byte[] img_RGB = Conversion.convertRGBEnJPEG(output);
        return new ResponseEntity<>(img_RGB,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("Image => " + id + " is not found !", HttpStatus.NOT_FOUND );
  } // exemple d'appel = GET http://localhost:8181/images/{id}/rgb?red=200&green=0&blue=0

  @RequestMapping(value = "/images/{id}/threshold", method=RequestMethod.GET , produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImage_Threshold(@PathVariable("id")long id, @RequestParam("number") int N){
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()){
      Planar<GrayU8> input = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")) {
        try {
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          int numBands = input_image_png.getNumBands();
          if (numBands == 3) {
            GrayLevelProcessing.thresholdColorTest(input_image_png, N);
          } else {
            GrayLevelProcessing.threshold(input_image_png.getBand(0), N);
          }
          byte[] data_threshold = Conversion.convertRGBEnJPEG(input_image_png);
          return new ResponseEntity<>(data_threshold, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(e, HttpStatus.NOT_FOUND);
        }
      }else{
        int numBands = input.getNumBands();
        if (numBands == 3){
          GrayLevelProcessing.thresholdColorTest(input, N);
        }
        else{
          GrayLevelProcessing.threshold(input.getBand(0), N);
        }
        byte[] data_threshold = Conversion.convertRGBEnJPEG(input);
        return new ResponseEntity<>(data_threshold,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("L'image " + id + " n'as pas été trouvé!" ,HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/threshold?number=127
  
  // APPLICATION DES GRADIENTS && CONVOLUTION
  @RequestMapping(value = "/images/{id}/prewitt", method=RequestMethod.GET , produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImage_Prewitt(@PathVariable("id")long id){
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()){
      Planar<GrayU8> input = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")) {
        try {
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          int numBands = input_image_png.getNumBands();
          Planar<GrayU8> output = new Planar<>(GrayU8.class, input_image_png.width,input_image_png.height, numBands);
          if (numBands == 3) {
            Convolution.gradientImagePrewittColor(input_image_png, output);
          } else {
            Convolution.gradientImagePrewitt(input_image_png.getBand(0), output.getBand(0));;
          }
          byte[] data_prewitt = Conversion.convertRGBEnJPEG(output);
          return new ResponseEntity<>(data_prewitt, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(e, HttpStatus.NOT_FOUND);
        }
      }else{
        int numBands = input.getNumBands();
        Planar<GrayU8> output = new Planar<>(GrayU8.class, input.width,input.height, numBands);
        if (numBands == 3) {
          Convolution.gradientImagePrewittColor(input, output);
        } else {
          Convolution.gradientImagePrewitt(input.getBand(0), output.getBand(0));;
        }
        byte[] data_prewitt = Conversion.convertRGBEnJPEG(output);
        return new ResponseEntity<>(data_prewitt,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("L'image " + id + " n'as pas été trouvé!" ,HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/prewitt

  @RequestMapping(value = "/images/{id}/sobel", method=RequestMethod.GET , produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImage_Sobel(@PathVariable("id")long id){
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()){
      Planar<GrayU8> input = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")) {
        try {
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          int numBands = input_image_png.getNumBands();
          Planar<GrayU8> output = new Planar<>(GrayU8.class, input_image_png.width,input_image_png.height, numBands);
          if (numBands == 3) {
            Convolution.gradientImageSobelColor(input_image_png, output);
          } else {
            Convolution.gradientImageSobel(input_image_png.getBand(0), output.getBand(0));;
          }
          byte[] data_sobel = Conversion.convertRGBEnJPEG(output);
          return new ResponseEntity<>(data_sobel, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(e, HttpStatus.NOT_FOUND);
        }
      }else{
        int numBands = input.getNumBands();
        Planar<GrayU8> output = new Planar<>(GrayU8.class, input.width,input.height, numBands);
        if (numBands == 3) {
          Convolution.gradientImageSobelColor(input, output);
        } else {
          Convolution.gradientImageSobel(input.getBand(0), output.getBand(0));;
        }
        byte[] data_sobel = Conversion.convertRGBEnJPEG(output);
        return new ResponseEntity<>(data_sobel,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("L'image " + id + " n'as pas été trouvé!" ,HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/sobel

  @RequestMapping(value = "/images/{id}/sharpen", method=RequestMethod.GET , produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImage_Sharpen(@PathVariable("id")long id){
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()){
      Planar<GrayU8> input = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")) {
        try {
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          int numBands = input_image_png.getNumBands();
          Planar<GrayU8> output = new Planar<>(GrayU8.class, input_image_png.width,input_image_png.height, numBands);
          if (numBands == 3) {
            Convolution.gradientImageSharpenColor(input_image_png, output);
          } else {
            Convolution.gradientImageSharpen(input_image_png.getBand(0), output.getBand(0));
          }
          byte[] data_sobel = Conversion.convertRGBEnJPEG(output);
          return new ResponseEntity<>(data_sobel, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(e, HttpStatus.NOT_FOUND);
        }
      }else{
        int numBands = input.getNumBands();
        Planar<GrayU8> output = new Planar<>(GrayU8.class, input.width,input.height, numBands);
        if (numBands == 3) {
          Convolution.gradientImageSharpenColor(input, output);
        } else {
          Convolution.gradientImageSharpen(input.getBand(0), output.getBand(0));
        }
        byte[] data_sobel = Conversion.convertRGBEnJPEG(output);
        return new ResponseEntity<>(data_sobel,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("L'image " + id + " n'as pas été trouvé!" ,HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/sharpen

  @RequestMapping(value = "/images/{id}/laplacian", method=RequestMethod.GET , produces = MediaType.IMAGE_JPEG_VALUE)
  public ResponseEntity<?> getImageLaplacian(@PathVariable("id")long id){
    Optional<Image> image = imageDao.retrieve(id);
    if (image.isPresent()){
      Planar<GrayU8> input = Conversion.ChargerImage(image.get());
      String[] recup = image.get().getName().split("\\.");
      String extension = recup[1];
      if (extension.equals("png")) {
        try {
          byte[] data_jpg = Conversion.convertPNGToJPEG(image.get().getData());
          Image image_png_to_jpg = new Image(image.get().getId(), image.get().getName(), data_jpg, image.get().getSize(), image.get().getType(), image.get().getUser_id(), image.get().getLikes());
          Planar<GrayU8> input_image_png = Conversion.ChargerImage(image_png_to_jpg);
          int numBands = input_image_png.getNumBands();
          Planar<GrayU8> output = new Planar<>(GrayU8.class, input_image_png.width,input_image_png.height, numBands);
          if (numBands == 3) {
            Convolution.gradientImageLaplacianColor(input_image_png, output);
          } else {
            Convolution.gradientImageLaplacian(input_image_png.getBand(0), output.getBand(0));
          }
          byte[] data_sobel = Conversion.convertRGBEnJPEG(output);
          return new ResponseEntity<>(data_sobel, HttpStatus.OK);
        } catch (IOException e) {
            return new ResponseEntity<>(e, HttpStatus.NOT_FOUND);
        }
      }else{
        int numBands = input.getNumBands();
        Planar<GrayU8> output = new Planar<>(GrayU8.class, input.width,input.height, numBands);
        if (numBands == 3) {
          Convolution.gradientImageLaplacianColor(input, output);
        } else {
          Convolution.gradientImageLaplacian(input.getBand(0), output.getBand(0));
        }
        byte[] data_sobel = Conversion.convertRGBEnJPEG(output);
        return new ResponseEntity<>(data_sobel,HttpStatus.OK);
      }
    }
    return new ResponseEntity<>("L'image " + id + " n'as pas été trouvé!" ,HttpStatus.NOT_FOUND);
  } // exemple d'appel = GET http://localhost:8181/images/{id}/laplacian

}


