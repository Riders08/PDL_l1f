package pdl.backend;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import static org.junit.jupiter.api.Assertions.*;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(OrderAnnotation.class)
public class ImageDaoTests {

	@Autowired
	private ImageDao imageDao;

	@BeforeAll
	public static void reset() {
		// reset Image class static counter
		ReflectionTestUtils.setField(Image.class, "count", Long.valueOf(0));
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
			if (!(image.getName().endsWith(".jpg") || image.getName().endsWith(".jpeg") || image.getName().endsWith(".png")) /*|| !image.getName().endsWith(".gif")*/){
				fail("Image " + image.getId() + " n'est pas de type JPEG");
			}
		}
	}

	@Test
	@Order(3)
	public void retrievegoodID() {
		Optional<Image> img = imageDao.retrieve(1);
		assertTrue(img.isPresent(), "L'image doit exister.");
		assertEquals("comment_ça.jpg", img.get().getName(), "L'image récupérée ne correspond pas à la page 404.");
	}

	@Test
	@Order(4)
	public void retrievebadID() {
		Optional<Image> img = imageDao.retrieve(-1);
		assertFalse(img.isPresent(), "L'image ne doit pas exister.");
	}


	@Test
	@Order(5)
	public void createGoodImage() {
		List<Image> list_images = imageDao.retrieveAll();
		Image img = new Image(-1, "images/404.jpg", new byte[0], "flemme", "flemme"); 
		imageDao.create(img);
		List<Image> new_list_images = imageDao.retrieveAll();
		assertEquals(list_images.size() + 1, new_list_images.size(), "La taille de la liste des images n'a pas changé.");
	}

	@Test
	@Order(6)
	public void createBadImage() {
		List<Image> list_images = imageDao.retrieveAll();
		Image img = new Image(-1, "images/noeiovne/obvoebruvbeob.jpg", new byte[0], "flemme", "flemme");
		imageDao.create(img);
		List<Image> new_list_images = imageDao.retrieveAll();
		assertEquals(list_images.size(), new_list_images.size(), "La taille de la liste des images a changé malgré l'ajout d'une image invalide.");
	}


	@Test
	@Order(7)
	public void deleteGoodImage() {
		List<Image> list_images = imageDao.retrieveAll();
		Image img = new Image(-1, "images/404.jpg", new byte[0], "flemme", "flemme");
		imageDao.delete(img);		
		List<Image> new_list_images = imageDao.retrieveAll();
		assertEquals(list_images.size() - 1, new_list_images.size(), "La taille de la liste des images n'a pas changé.");
	}

	@Test
	@Order(8)
	public void deleteBadImage() {
		List<Image> list_images = imageDao.retrieveAll();
		Image img = new Image(-1, "images/noei/ovneobvoebruvbeob.jpg", new byte[0], "flemme", "flemme");
		Optional<Image> existingImg = imageDao.retrieve(img.getId());
		if (!existingImg.isPresent()) {
			imageDao.delete(img);  
		}
		List<Image> new_list_images = imageDao.retrieveAll();
		assertEquals(list_images.size(), new_list_images.size(), "La taille de la liste des images a changé malgré la suppression d'une image inexistante.");
	}

	@Test
	@Order(9)
	void TestImagesWithBadExtensions() {
		List<Image> images = imageDao.retrieveAll();
		int expectedImageCount = 0;
		for (Image img : images) {
			if (img.getName().endsWith(".jpg") || img.getName().endsWith(".jpeg") || img.getName().endsWith(".png")) {
				expectedImageCount++;
			}
		}
		File src;
		try {
			src = new ClassPathResource("images/").getFile();
			File[] files = src.listFiles((dir, name) -> name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png"));
			assertEquals(expectedImageCount, files.length, "Le nombre d'images dans le dossier ne correspond pas au nombre de fichiers correct dans le dossier");
		} catch (IOException e) {
			fail("Erreur lors de l'accès au dossier des images : " + e.getMessage());
		}
	}

	@Test
	@Order(10)
	void testMissingImagesDirectory() {
        File folder = new File("images");
        if (folder.exists()) {
            folder.delete();
        }

        try {
            File imagesFolder = new File("images");
			if (!imagesFolder.exists() || !imagesFolder.isDirectory()) {
				throw new IOException("Le dossier images n'existe pas");
			}
            fail("Une exception aurait dû être lancée car le dossier images est absent");
        } catch (IOException e) {
            assertEquals("Le dossier images n'existe pas", e.getMessage());
        }
    }
}
