package pdl.backend;

import pdl.backend.*;
import pdl.backend.controllers.ImageController;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(OrderAnnotation.class)
public class ImageDaoTests {

	@Autowired
	private ImageDao imageDao;

	private static final String TEST_IMG_PATH = "src/main/resources/test.jpg";
	@Autowired
	private ImageController imageController;


	@BeforeEach
	public void setUp() {
		// Met le contrôleur en mode test avant chaque test
		imageController.setTestMode(true);
	}

	@Test
	@Order(1)
	void RetrieveAllImages() {
        List<Image> images = imageDao.retrieveAll();
        assertNotNull(images);
        assertFalse(images.isEmpty(), "La liste des images ne doit pas être vide");
    }

	@Test
	@Order(2)
	void ListImageBadType() {
		List<Image> images = imageDao.retrieveAll();
		for( Image image : images){
			if (!(image.getName().endsWith(".jpg") || image.getName().endsWith(".jpeg") || image.getName().endsWith(".png") || image.getName().endsWith(".gif")) ){
				fail("Image " + image.getId() + " n'est pas de type JPEG");
			}
		}
	}

	@Test
	@Order(3)
	public void retrievegoodID() {
		Optional<Image> img = imageDao.retrieve(1);
		assertTrue(img.isPresent(), "L'image doit exister.");
		assertEquals("power.jpg", img.get().getName(), "L'image récupérée ne correspond pas à la page 404.");
	}

	@Test
	@Order(4)
	public void retrievebadID() {
		Optional<Image> img = imageDao.retrieve(0);
		assertFalse(img.isPresent(), "L'image ne doit pas exister.");
	}


	@Test
	@Order(5)
	public void createGoodImage() {
		try{
			File testDir = new File("src/main/resources/images");
			if (!testDir.exists()) {
				testDir.mkdirs(); 
			}
			File[] fileslength = testDir.listFiles();
			int initialFileCount;
			if (fileslength != null){
				initialFileCount=fileslength.length;
			}else{
				initialFileCount= 0;
			}
			byte[] imageData = Files.readAllBytes(Paths.get(TEST_IMG_PATH));
			Image tempImage = new Image(-1, "test_to_create.jpg", imageData, "flemme", MediaType.IMAGE_JPEG);
			MediaType mediaType = tempImage.extractMediaType(tempImage.getName());
			Image img = new Image(-1, "test_to_create.jpg", imageData, tempImage.getSize(), mediaType);
			System.out.print(fileslength.length);
			imageDao.create(img);
			System.out.print(fileslength.length);
			File[] filesAfter = testDir.listFiles();
			int newFileCount; 
			if (filesAfter != null) {
				newFileCount = filesAfter.length;
			} else{
				newFileCount = 0;
			}
			assertEquals(initialFileCount + 1, newFileCount, "La taille de la liste des images n'a pas changé.");
		} catch(IOException e){
			fail("erreur execution test createdGoodImage");
		}
	}
 
	@Test
	@Order(6)
	public void createBadImage() {
		try{
			File testDir = new File("src/main/resources/images");
			if (!testDir.exists()) {
				testDir.mkdirs(); 
			}
			File[] fileslength = testDir.listFiles();
			int initialFileCount;
			if (fileslength != null){
				initialFileCount=fileslength.length;
			}else{
				initialFileCount= 0;
			}
			byte[] imageData = Files.readAllBytes(Paths.get(TEST_IMG_PATH));
			Image tempImage = new Image(-1, "test_to_create_bad.txt", imageData, "flemme", MediaType.APPLICATION_OCTET_STREAM);
			MediaType mediaType = tempImage.extractMediaType(tempImage.getName());
			Image img = new Image(-1, "test_to_create_bad.txt", imageData, tempImage.getSize(), mediaType);
			imageDao.create(img);
			File[] filesAfter = testDir.listFiles();
			int newFileCount;
			if (filesAfter != null) {
				newFileCount = filesAfter.length;
			} else{
				newFileCount = 0;
			}
			assertEquals(initialFileCount , newFileCount, "La taille de la liste des images a changé malgré l'ajout d'une image invalide.");
		} catch(IOException e){
			fail("erreur execution test createdBadImage");
		}
	}

	/*@Test
	@Order(7)
	public void deleteImage() {
		try {

			File testDir = new File("src/main/resources/images");
			if (!testDir.exists()) {
				testDir.mkdirs();
			}
			byte[] imageData = Files.readAllBytes(Paths.get(TEST_IMG_PATH));
			Image img = new Image(-1, "test_to_delete.jpg", imageData, "flemme", MediaType.IMAGE_JPEG);
			imageDao.create(img);
			List<Image> imagesBefore = imageDao.retrieveAll();
			Image imageToDelete = imagesBefore.get(imagesBefore.size() - 1);
			File[] filesBefore = testDir.listFiles();
			int initialFileCount;
			if (filesBefore != null){
				initialFileCount=filesBefore.length;
			}else{
				initialFileCount= 0;
			}
			imageDao.delete(imageToDelete);
			File[] filesAfter = testDir.listFiles();
			int newFileCount;
			if (filesAfter != null) {
				newFileCount = filesAfter.length;
			} else{
				newFileCount = 0;
			}
			assertEquals(initialFileCount - 1, newFileCount, "La taille de la liste des fichiers n'a pas diminué après suppression");
		} catch (Exception e) {
			fail("Erreur lors de l'exécution du test deleteImage : " + e.getMessage());
		}
	}*/
	

	@Test
	@Order(8)
	void TestImagesWithBadExtensions() {
		List<Image> images = imageDao.retrieveAll();
		int expectedImageCount = 0;
		System.out.println(images.size());
		for (Image img : images) {
			if (img.getName().endsWith(".jpg") || img.getName().endsWith(".jpeg")|| img.getName().endsWith(".gif") || img.getName().endsWith(".png")) {
				expectedImageCount++;
			} else {
				fail("Il y a une image avec une mauvaise extension dans la base de données");
			}
		}
		assertEquals(expectedImageCount, images.size(), "Le nombre d'images dans le dossier ne correspond pas au nombre de fichiers correct dans le dossier");
	}


	@AfterEach
	public void cleanUp() {
		File testDir = new File("src/main/resources/images");
		if (testDir.exists()) {
			for (File file : testDir.listFiles()) {
				file.delete();
			}
		}
	}
}
