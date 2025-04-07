package pdl.backend.controllers;

import boofcv.struct.image.GrayF32;
import boofcv.struct.image.GrayU8;
import boofcv.struct.image.Planar;
import boofcv.io.image.ConvertBufferedImage;
import pdl.backend.imageprocessing.*;
import pdl.backend.Users;
import pdl.backend.UsersDao;
import pdl.backend.Image;
import pdl.backend.ImageDao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import boofcv.alg.color.ColorHsv;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;



@RestController

public class UtilisateursController {

  @Autowired
  private ObjectMapper mapper;
  private final UsersDao usersDao;
  private boolean isConnected = false;


  public UtilisateursController(UsersDao usersDao) {
    this.usersDao = usersDao;
  }

  public void setTestMode(boolean isConnected){
    this.isConnected = isConnected;
    this.usersDao.setTestMode(isConnected);
  }

  public boolean isConnected(){
    return this.isConnected;
  }

  @RequestMapping(value = "/utilisateurs/{username}/{password}", method=RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> getConnection(@PathVariable("username") String username, @PathVariable("password") String password ) {
    Optional<Users> user = usersDao.retrieve(username, password);
    if (user.isPresent()){
      isConnected = true;
      return ResponseEntity.ok().body(user.get());
    }
    return new ResponseEntity<>("This user with this username and password does not exist", HttpStatus.NOT_FOUND);
  } // curl -X GET "http://localhost:8181/utilisateurs/admin/Lucas&KyrianBOSS"
  
  @RequestMapping(value = "/utilisateurs", method=RequestMethod.GET)
  public ResponseEntity<?> getDeconnection(@PathVariable("username") String username, @PathVariable("password") String password ) {
    Optional<Users> user = usersDao.retrieve(username, password);
    if (user.isPresent()){
      isConnected = false;
      return ResponseEntity.ok().body(user.get());
    }
    return new ResponseEntity<>("This user with this username and password does not exist", HttpStatus.NOT_FOUND);
  }



  @RequestMapping(value = "/utilisateurs/{id}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> getUtilisateur(@PathVariable("id") long id) {
    System.out.println("Requête reçue pour l'ID: " + id); 
    Optional<Users> user = usersDao.retrieve(id);
    System.out.println("Utilisateur trouvé: " + user);
    if (user.isPresent()) {
      return ResponseEntity.ok().body(user.get());
    }
    return new ResponseEntity<>("User id=" + id + " not found.", HttpStatus.NOT_FOUND);
  } // curl -X GET "http://localhost:8181/utilisateurs/1" 

  @RequestMapping(value = "/utilisateurs", method = RequestMethod.POST)
  public ResponseEntity<?> addUtilisateur(@RequestParam("username") String username, @RequestParam("password") String password) {
    if (username == null || password == null) {
      return new ResponseEntity<>("Username and Password are required", HttpStatus.BAD_REQUEST);
    }
    try{
      Users user = new Users(-1,username, password, false, null);
      usersDao.create(user);
    } catch (Exception e) {
      System.err.println("Failed to insert user: " + e.getMessage());
      return new ResponseEntity<>("Failed to create user", HttpStatus.NO_CONTENT);
    }
    return new ResponseEntity<>("User created", HttpStatus.CREATED);
  } // curl -X POST "http://localhost:8181/utilisateurs" -d "username=testuser&password=testpassword"

  @RequestMapping(value = "/utilisateurs/{id}", method = RequestMethod.DELETE)
  public ResponseEntity<?> deleteUtilisateur(@PathVariable("id") long id) {
    Optional<Users> user = usersDao.retrieve(id);
    if(user.isPresent() && (user.get().getRole() == false)){
      usersDao.delete(user.get());
      return new ResponseEntity<>("This User was destruct",HttpStatus.OK);
    }
    if(user.isPresent() && user.get().getRole()){
      return new ResponseEntity<>("You cannot destroy the admin account",HttpStatus.NOT_ACCEPTABLE);
    }
    return new ResponseEntity<>("This User doesn't find", HttpStatus.NOT_FOUND);
  } // curl -X DELETE "http://localhost:8181/utilisateurs/3"

  @RequestMapping(value = "/utilisateurs", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  @ResponseBody
  public ArrayNode getUtilisateurs(){
    List<Users> users = usersDao.retrieveAll();
    ArrayNode nodes = mapper.createArrayNode();
    for(Users user: users ){
      ObjectNode objectNode = mapper.createObjectNode();
      objectNode.put("id", user.getId());
      objectNode.put("username", user.getUserName());
      objectNode.put("password", user.getPassword());
      objectNode.put("isAdmin", user.getRole());
      ArrayNode user_images = mapper.createArrayNode();
      for(Image img : user.getOurImages()){
        ObjectNode objectNodeImg = mapper.createObjectNode();
        objectNodeImg.put("id", img.getId());
        objectNodeImg.put("name", img.getName());
        user_images.add(objectNodeImg);
      }
      objectNode.set("images", user_images);
      ArrayNode images_likes = mapper.createArrayNode();
      for(Image img : user.getImagesLikes()){
        ObjectNode objectNodeImgLikes = mapper.createObjectNode();
        objectNodeImgLikes.put("id", img.getId());
        objectNodeImgLikes.put("name", img.getName());
        images_likes.add(objectNodeImgLikes);
      }
      objectNode.set("images_like", images_likes);
      nodes.add(objectNode);
    }
    return nodes;
  } // curl -X GET "http://localhost:8181/images" --output images.json

 
}