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
import java.io.File;
import com.jayway.jsonpath.JsonPath;
import org.springframework.mock.web.MockHttpSession;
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
        imageController.setTestMode(true);
    }
/* 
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
*/
	@Test
	@Order(4)
	public void createImageShouldReturnUnsupportedMediaType() throws Exception {
		MockMultipartFile multipartFile = new MockMultipartFile("file", "test.jpg", "text/plain", "Test".getBytes());
		this.mockMvc.perform(MockMvcRequestBuilders.multipart("/images").file(multipartFile))
				.andExpect(status().isUnauthorized());
	}
	

	@Test
	@Order(5)
	public void createImageShouldSuccess() throws Exception {
		MockHttpSession session = (MockHttpSession) this.mockMvc.perform(
			get("/login/admin/Lucas&KyrianBOSS"))
			.andExpect(status().isAccepted())
			.andReturn()
			.getRequest()
			.getSession();

		MockMultipartFile multipartFile = new MockMultipartFile(
			"file", "test.jpg", "image/jpeg", "test image content".getBytes());

		this.mockMvc.perform(
			MockMvcRequestBuilders.multipart("/images")
					.file(multipartFile)
					.session(session))
			.andExpect(status().isCreated());
	}


	@Test
	@Order(6)
	public void deleteImagesShouldReturnMethodNotAllowed() throws Exception {
		this.mockMvc.perform(delete("/images"))
		.andExpect(status().isMethodNotAllowed());
	}

	@Test
	@Order(7)
	public void deleteImageShouldReturnNotFound() throws Exception {
		MockHttpSession session = (MockHttpSession) this.mockMvc.perform(
			get("/login/admin/Lucas&KyrianBOSS"))
			.andExpect(status().isAccepted())
			.andReturn()
			.getRequest()
			.getSession();
		this.mockMvc.perform(delete("/images/0").session(session))
			.andExpect(status().isNotFound());
	}
/* 
	@Test
	@Order(9)
	public void getImageListCheckTypeSuccess() throws Exception {
		this.mockMvc.perform(get("/images"))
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
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$[0].type").isString()) 
			.andExpect(jsonPath("$[0].type").value(not(MediaType.TEXT_PLAIN_VALUE))); 
	}

	@Test
	@Order(11)
	public void getMetadonneesReturnSuccess() throws Exception {
		this.mockMvc.perform(get("/images/1/metadonnees"))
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
			.andExpect(status().isNotFound()); 
	}*/

	@Test
	@Order(13)
	public void getImageSimilarCheckTypeSuccess() throws Exception {
		this.mockMvc.perform(get("/images/1/similar?number=2&descriptor=3D"))
			.andExpect(status().isOk());
	}

	@Test
	@Order(14)
	public void getImageSimilarCheckInvalidType() throws Exception {
		this.mockMvc.perform(get("/images/0/similar?number=2&descriptor=3D"))
			.andExpect(status().isNotFound());
	}

	@Test
	@Order(15)
	public void getGriserImageReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/griser"))
			.andExpect(status().isOk());
		}
	}

	@Test
	@Order(16)
	public void getGriserImageReturnFailureRequestOrTYPE() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/griser"))
			.andExpect(status().isNotFound());
		}
	}

	@Test
	@Order(17)
	public void getMeanFilterImageReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/filter?number=0"))
			.andExpect(status().isOk());
		}
	}

	@Test
	@Order(18)
	public void getMeanFilterImageReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/filter?number=0"))
			.andExpect(status().isNotFound());
		}
	}
	@Test
	@Order(19)
	public void getExtensionImageReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/ext"))
			.andExpect(status().isOk());
		}
	}

	@Test
	@Order(20)
	public void getExtensionImageReturnFailure() throws Exception {
		this.mockMvc.perform(get("/images/0/ext"))
		.andDo(print())
		.andExpect(status().isNotFound());
	}
	
	@Test
	@Order(21)
	public void getModificationLuminosityReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/modif_lum?number=0"))
			.andExpect(status().isOk());
		}
	}
	@Test
	@Order(22)
	public void getModificationLuminosityReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/modif_lum?number=0"))
			.andExpect(status().isNotFound());
		}
	}
	
	@Test
	@Order(23)
	public void getImageTeinteHSVReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/hsv?teinte=0&saturation=1.0&valeur=1.0"))
			.andExpect(status().isNotFound());
		}
	}

	@Test
	@Order(24)
	public void getImageTeinteRGBReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/rgb?red=0&green=0&blue=0"))
			.andExpect(status().isOk());
		}
	}
	@Test
	@Order(25)
	public void getImageTeinteRGBReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/rgb?red=0&green=0&blue=0"))
			.andExpect(status().isNotFound());
		}
	}

	@Test
	@Order(26)
	public void getImage_ThresholdReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/threshold?number=0"))
			.andExpect(status().isOk());
		}
	}
	@Test
	@Order(27)
	public void getImage_ThresholdReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/threshold?number=0"))
			.andExpect(status().isNotFound());
		}
	}

    @Test
	@Order(28)
	public void getNegatifReturnFailure() throws Exception {
		this.mockMvc.perform(get("/images/0/negatif"))
			.andExpect(status().isNotFound()); 
	}

	@Test
	@Order(29)
	public void getNegatifImageReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/negatif"))
			.andExpect(status().isOk());
		}
	}

    @Test
	@Order(30)
	public void getAncienReturnFailure() throws Exception {
		this.mockMvc.perform(get("/images/0/ancien"))
			.andExpect(status().isNotFound()); 
	}

	@Test
	@Order(31)
	public void getAncienImageReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/ancien"))
			.andExpect(status().isOk());
		}
	}

    @Test
	@Order(32)
	public void getMiroirReturnFailure() throws Exception {
		this.mockMvc.perform(get("/images/1/miroir=testfailure"))
			.andExpect(status().isBadRequest()); 
	}

	@Test
	@Order(33)
	public void getMiroirHorizontalImageReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/miroir=horizontal"))
			.andExpect(status().isOk());
		}
	}

    @Test
	@Order(34)
	public void getMiroirVerticalImageReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/miroir=vertical"))
			.andExpect(status().isOk());
		}
	}

    @Test
	@Order(35)
	public void getRotateImageReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/rotate?degres=90"))
			.andExpect(status().isOk());
		}
	}

    @Test
	@Order(36)
	public void getRotateImageReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/rotate"))
			.andExpect(status().isBadRequest());
		}
	}

    @Test
	@Order(37)
	public void getRecadrerImageReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/recadrer?x=0&y=0&width=500&height=500"))
			.andExpect(status().isOk());
		}
	}

    @Test
	@Order(38)
	public void getRecadrerImageReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/recadrer?x=0&width=500&height=500"))
			.andExpect(status().isBadRequest());
		}
	}

	@Test
	@Order(39)
	public void getImagePixelReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/pixel?number=30"))
			.andExpect(status().isOk());
		}
	}

    @Test
	@Order(40)
	public void getImagePixelReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/pixel"))
			.andExpect(status().isBadRequest());
		}
	}

	@Test
	@Order(41)
	public void getImageModifContrasteReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/contraste?alpha=1&beta=0"))
			.andExpect(status().isOk());
		}
	}

    @Test
	@Order(42)
	public void getImageModifContrasteReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/contraste?beta=0"))
			.andExpect(status().isBadRequest());
		}
	}

	@Test
	@Order(43)
	public void getImagePrewittReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/prewitt"))
			.andExpect(status().isOk());
		}
	}

    @Test
	@Order(44)
	public void getImagePrewittReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/prewitt"))
			.andExpect(status().isNotFound());
		}
	}
	@Test
	@Order(45)
	public void getImageSobelReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/sobel"))
			.andExpect(status().isOk());
		}
	}

    @Test
	@Order(46)
	public void getImageSobelReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/sobel"))
			.andExpect(status().isNotFound());
		}
	}

	@Test
	@Order(47)
	public void getImageSharpenReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/sharpen"))
			.andExpect(status().isOk());
		}
	}

    @Test
	@Order(48)
	public void getImageSharpenReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/sharpen"))
			.andExpect(status().isNotFound());
		}
	}

	@Test
	@Order(49)
	public void getImageLaplacianReturnSuccess() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/1/laplacian"))
			.andExpect(status().isOk());
		}
	}

    @Test
	@Order(50)
	public void getImageLaplacianReturnFailure() throws Exception {
		if (imageController.isTestMode()) {
			this.mockMvc.perform(get("/images/0/laplacian"))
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
