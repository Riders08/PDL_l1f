package pdl.backend.controllers;

import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
// J'ai décidé de raccourcir toutes ces importations d'annotation autant tous mettre
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;


import jakarta.servlet.http.HttpSession;
import pdl.backend.Image;
import pdl.backend.Users;
import pdl.backend.UsersDao;



@RestController
public class UtilisateursController {

  @Autowired
  private ObjectMapper mapper;

  private final UsersDao usersDao;
  private boolean isTestMode = false;

  public void setTestMode(boolean isTestMode){
    this.isTestMode = isTestMode;
    this.usersDao.setTestMode(isTestMode);
  }

  public boolean isTestMode(){
    return this.isTestMode;
  }

  public UtilisateursController(UsersDao usersDao) {
    this.usersDao = usersDao;
  }

  @GetMapping(value = "/login/{username}/{password}", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> login(@PathVariable String username, @PathVariable String password, HttpSession session) {
    Optional<Users> user = usersDao.retrieve(username, password);
    if (user.isPresent()) {
      session.setAttribute("actuelUser", user.get());
      return ResponseEntity.status(HttpStatus.ACCEPTED).body(user);
    }
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Utilisateur ou mot de passe incorrect.\n");
  } // curl -X GET "http://localhost:8181/login/admin/Lucas&KyrianBOSS" -c cookies.txt


  @PostMapping("/logout")
  public ResponseEntity<?> logout(HttpSession session) {
    session.invalidate();
    System.out.println("Session invalidée.");
    return ResponseEntity.ok("Déconnexion réussie.\n");
  } // curl -X POST "http://localhost:8181/logout" -b cookies.txt

  @GetMapping("/status")
  public ResponseEntity<?> checkConnection(HttpSession session) {
    Users actuelUser = (Users) session.getAttribute("actuelUser");
    if (actuelUser != null) {
        return ResponseEntity.ok("Il y a bien un utilisateur connecté => " + actuelUser.getUserName() + "\n");
    } else {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Aucun utilisateur connecté.\n");
    }
  } // curl -X GET "http://localhost:8181/status" -b cookies.txt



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
    if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
      return new ResponseEntity<>("Username and Password are required", HttpStatus.BAD_REQUEST);
    }
    try{
      Users user = new Users(-1,username, password, false);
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
    if (user.isPresent()) {
      System.out.println("User found: " + user.get().getUserName());
    } else {
      System.out.println("User with ID " + id + " not found");
    }
    if(user.isPresent() && !user.get().getRole()) {
      usersDao.delete(user.get());
      return new ResponseEntity<>("This User was destruct", HttpStatus.OK);
    }
    if(user.isPresent() && user.get().getRole()) {
      return new ResponseEntity<>("You cannot destroy the admin account", HttpStatus.NOT_ACCEPTABLE);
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

  @RequestMapping(value = "/utilisateur/{username}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<?> getUtilisateurByUsername(@PathVariable("username") String username) {
    List<Users> allUsers = usersDao.retrieveAll();
    for (Users user : allUsers) {
      if (user.getUserName().equals(username)) {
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
        return ResponseEntity.ok(objectNode);
      }
    }
    return new ResponseEntity<>("Utilisateur non trouvé", HttpStatus.NOT_FOUND);
  } // curl -X GET http://localhost:8181/utilisateur/nomUtilisateur

}