package pdl.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import java.nio.file.Files;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import pdl.backend.controllers.ImageController;
import pdl.backend.controllers.UtilisateursController;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(OrderAnnotation.class)
public class UtilisateursControllerTests {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private UtilisateursController utilisateursController;

	@BeforeEach
    public void setUp() {
        // Met le contrôleur en mode test avant chaque test
        utilisateursController.setTestMode(true);
    }


	@Test
	@Order(1)
	public void getUtilisateurListShouldReturnSuccess() throws Exception {
		this.mockMvc.perform(get("/utilisateurs")).andDo(print()).andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

	@Test
	@Order(2)
	public void getUtilisateurShouldReturnNotFound() throws Exception {
		this.mockMvc.perform(get("/utilisateurs/0")).andDo(print()).andExpect(status().isNotFound());
	}
	
	@Test
	@Order(3)
	public void getImageShouldReturnSuccess() throws Exception {
		this.mockMvc.perform(get("/utilisateurs/1")).andExpect(status().isOk());
	}

	/*@Test
	@Order(4)
	public void createImageShouldReturnSuccess() throws Exception {
		Path imagePath = Paths.get("src/main/resources", "test.jpg").normalize();
    	byte[] imageBytes = Files.readAllBytes(imagePath);
    	MockMultipartFile multipartFile = new MockMultipartFile("file", "test.jpg", "image/jpeg", imageBytes);
		this.mockMvc.perform(MockMvcRequestBuilders.multipart("/images").file(multipartFile)).andDo(print())
				.andExpect(status().isCreated());
		File testImage = new File("src/main/resources/images/test.jpg");
    	assertTrue(testImage.exists(), "L'image test doit être apparu dans le dossier de test images.");
	}

	@Test
	@Order(5)
	public void createImageShouldReturnUnsupportedMediaType() throws Exception {
		MockMultipartFile multipartFile = new MockMultipartFile("file", "test.jpg", "text/plain", "Test".getBytes());
		this.mockMvc.perform(MockMvcRequestBuilders.multipart("/images").file(multipartFile)).andDo(print())
				.andExpect(status().isUnsupportedMediaType());
	}

	@Test
	@Order(6)
	public void deleteImagesShouldReturnMethodNotAllowed() throws Exception {
		this.mockMvc.perform(delete("/images")).andDo(print()).andExpect(status().isMethodNotAllowed());
	}

	@Test
	@Order(7)
	public void deleteImageShouldReturnNotFound() throws Exception {
		this.mockMvc.perform(delete("/images/0")).andDo(print()).andExpect(status().isNotFound());
	}

	@Test
	@Order(8)
	public void deleteImageShouldReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(delete("/images/1")).andDo(print()).andExpect(status().isOk());
		}
	}// Test a finir
*/
	@Test
	@Order(9)
	public void getImageListCheckTypeSuccess() throws Exception {
		this.mockMvc.perform(get("/utilisateurs"))
			.andDo(print())
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$[0].id").isNumber()) 
			.andExpect(jsonPath("$[0].username").isString()) 
			.andExpect(jsonPath("$[0].password").isString()) 
			.andExpect(jsonPath("$[0].isAdmin").isBoolean())
			.andExpect(jsonPath("$[0].images").isArray()) 
			.andExpect(jsonPath("$[0].images_like").isArray());
	}

	@Test
	@Order(10)
	public void getImageListCheckInvalidType() throws Exception {
		this.mockMvc.perform(get("/utilisateurs"))
			.andDo(print())
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$[0].username").isString()) 
			.andExpect(jsonPath("$[0].password").value(not(MediaType.TEXT_PLAIN_VALUE))); 
	}

}
