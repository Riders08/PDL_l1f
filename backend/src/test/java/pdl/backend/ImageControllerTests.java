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

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(OrderAnnotation.class)
public class ImageControllerTests {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private ImageController imageController;

	@BeforeEach
    public void setUp() {
        // Met le contrôleur en mode test avant chaque test
        imageController.setTestMode(true);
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
	@Order(11)
	public void getMetadonneesReturnSuccess() throws Exception {
		this.mockMvc.perform(get("/images/1/metadonnees"))
			.andDo(print())
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$[0].id").isNumber()) 
			.andExpect(jsonPath("$[0].name").isString()) 
			.andExpect(jsonPath("$[0].type").isString()) 
			.andExpect(jsonPath("$[0].type").value((MediaType.IMAGE_JPEG_VALUE)));
	}

	@Test
	@Order(12)
	public void getMetadonneesReturnFailure() throws Exception {
		this.mockMvc.perform(get("/images/0/metadonnees"))
			.andDo(print())
			.andExpect(status().isNotFound()); 
	}

	@Test
	@Order(13)
	public void getGriserImageReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/griser"))
			.andDo(print())
			.andExpect(status().isOk());
		}
	}

	@Test
	@Order(14)
	public void getGriserImageReturnFailureRequestOrTYPE() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/griser"))
			.andDo(print())
			.andExpect(status().isNotFound());
		}
	}

	@Test
	@Order(15)
	public void getMeanFilterImageReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/filter?number=0"))
			.andDo(print())
			.andExpect(status().isOk());
		}
	}

	@Test
	@Order(16)
	public void getMeanFilterImageReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/filter?number=0"))
			.andDo(print())
			.andExpect(status().isNotFound());
		}
	}
	@Test
	@Order(17)
	public void getExtensionImageReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/ext"))
			.andDo(print())
			.andExpect(status().isOk());
		}
	}

	@Test
	@Order(18)
	public void getExtensionImageReturnFailure() throws Exception {
		this.mockMvc.perform(get("/images/0/ext"))
		.andDo(print())
		.andExpect(status().isNotFound());
	}
	
	@Test
	@Order(19)
	public void getModificationLuminosityReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/modif_lum?number=0"))
			.andDo(print())
			.andExpect(status().isOk());
		}
	}
	@Test
	@Order(20)
	public void getModificationLuminosityReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/modif_lum?number=0"))
			.andDo(print())
			.andExpect(status().isNotFound());
		}
	}
	@Test
	@Order(21)
	public void getImageTeinteHSVReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/hsv?teinte=0&saturation=1.0&valeur=1.0"))
			.andDo(print())
			.andExpect(status().isOk());
		}
	}
	@Test
	@Order(22)
	public void getImageTeinteHSVReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/hsv?teinte=0&saturation=1.0&valeur=1.0"))
			.andDo(print())
			.andExpect(status().isNotFound());
		}
	}
	@Test
	@Order(23)
	public void getImageTeinteRGBReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/rgb?red=0&green=0&blue=0"))
			.andDo(print())
			.andExpect(status().isOk());
		}
	}
	@Test
	@Order(24)
	public void getImageTeinteRGBReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/rgb?red=0&green=0&blue=0"))
			.andDo(print())
			.andExpect(status().isNotFound());
		}
	}

	@Test
	@Order(25)
	public void getImage_ThresholdReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/threshold?number=0"))
			.andDo(print())
			.andExpect(status().isOk());
		}
	}
	@Test
	@Order(26)
	public void getImage_ThresholdReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/threshold?number=0"))
			.andDo(print())
			.andExpect(status().isNotFound());
		}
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
