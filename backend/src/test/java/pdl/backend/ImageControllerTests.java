package pdl.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.hamcrest.Matchers.not;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import pdl.backend.controllers.ImageController;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(OrderAnnotation.class)
public class ImageControllerTests {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private ImageController imageController;

	@BeforeAll
	public static void reset() {
		// reset Image class static counter
		ReflectionTestUtils.setField(Image.class, "count", Long.valueOf(0));
	}


	@BeforeEach
    public void setUp() {
        // Met le contrôleur en mode test avant chaque test
        ReflectionTestUtils.setField(imageController, "isTestMode", true);
    }


	@Test
	@Order(1)
	public void getImageListShouldReturnSuccess() throws Exception {
		this.mockMvc.perform(get("/images")).andDo(print()).andExpect(status().isOk())
				.andExpect(content().contentType(MediaType.APPLICATION_JSON));
	}

	@Test
	@Order(2)
	public void getImageShouldReturnNotFound() throws Exception {
		this.mockMvc.perform(get("/images/0")).andDo(print()).andExpect(status().isNotFound());
	}
	
	@Test
	@Order(3)
	public void getImageShouldReturnSuccess() throws Exception {
		this.mockMvc.perform(get("/images/1")).andExpect(status().isOk());
	}

	@Test
	@Order(4)
	public void createImageShouldReturnSuccess() throws Exception {
		Path imagePath = Paths.get("../images", "test.jpg").normalize();
    	byte[] imageBytes = Files.readAllBytes(imagePath);
    	MockMultipartFile multipartFile = new MockMultipartFile("file", "test.jpg", "image/jpeg", imageBytes);
		this.mockMvc.perform(MockMvcRequestBuilders.multipart("/images").file(multipartFile)).andDo(print())
				.andExpect(status().isCreated());
	}

	@Test
	@Order(5)
	public void createImageShouldReturnUnsupportedMediaType() throws Exception {
		MockMultipartFile multipartFile = new MockMultipartFile("file", "test.jpg", "text/plain", "Test".getBytes());
		this.mockMvc.perform(MockMvcRequestBuilders.multipart("/images").file(multipartFile)).andDo(print())
				.andExpect(status().isUnsupportedMediaType());
	}

	@Test
	@Order(9)
	public void getImageListCheckTypeSuccess() throws Exception {
		this.mockMvc.perform(get("/images"))
			.andDo(print())
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$[0].id").isNumber()) 
			.andExpect(jsonPath("$[0].name").isString()) 
			.andExpect(jsonPath("$[0].type").isString()) 
			.andExpect(jsonPath("$[0].type").value((MediaType.IMAGE_JPEG_VALUE))); 
	}

	@Test
	@Order(10)
	public void getImageListCheckInvalidType() throws Exception {
		this.mockMvc.perform(get("/images"))
			.andDo(print())
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$[0].type").isString()) 
			.andExpect(jsonPath("$[0].type").value(not(MediaType.TEXT_PLAIN_VALUE))); 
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

	/*@Test
	@Order(8)
	public void deleteImageShouldReturnSuccess() throws Exception {
		this.mockMvc.perform(delete("/images/1")).andDo(print()).andExpect(status().isOk());
	}*/// Test CORRECTE mais a ne pas appliquer car il supprime une image de façon definitive du coup

	@AfterEach
	public void cleanup() throws Exception {
		// Suppression de l'image après chaque test
		Path pathToDelete = Paths.get("src/main/resources/images", "test.jpg").normalize(); 
		if (Files.exists(pathToDelete)) {
			Files.delete(pathToDelete);
			System.out.println("Deleted image at path: " + pathToDelete);
		} else {
			System.out.println("Image not found at path: " + pathToDelete);
		}
	}

}
