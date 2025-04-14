package pdl.backend;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import pdl.backend.controllers.UtilisateursController;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(OrderAnnotation.class)
public class ControllerUtilisateursTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
	private UtilisateursController UtilisateursController;

    @BeforeEach
    public void setUp()throws Exception {
        UtilisateursController.setTestMode(true);
    }
    @Test
    @Order(1)
    public void loginShouldReturnSuccessForValidCredentials() throws Exception {
        this.mockMvc.perform(get("/login/admin/Lucas&KyrianBOSS"))
            .andExpect(status().isAccepted());
    }
 
    @Test
    @Order(2)
    public void logoutShouldReturnSuccess() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.post("/logout"))
            .andExpect(status().isOk());
    }

    
    @Test
    @Order(3)
    public void createUserShouldReturnFailure() throws Exception {
        this.mockMvc.perform(post("/utilisateurs")
                            .param("username","")
                            .param("password",""))
            .andExpect(status().isBadRequest());
    }
    
    @Test
    @Order(4)
    public void getUtilisateurShouldReturnNotFound() throws Exception {
        this.mockMvc.perform(get("/utilisateurs/0"))
            .andExpect(status().isNotFound());
    }

    @Test
    @Order(5)
    public void getUtilisateurListShouldReturnSuccess() throws Exception {
        this.mockMvc.perform(get("/utilisateurs"))
            .andExpect(status().isOk());
    }

    @Test
    @Order(6)
    public void loginShouldReturnUnauthorizedForInvalidCredentials() throws Exception {
        this.mockMvc.perform(get("/login/admin/wrongPassword"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(7)
    public void deleteUtilisateurShouldReturnNotFound() throws Exception {
        this.mockMvc.perform(delete("/utilisateurs/0"))
            .andExpect(status().isNotFound());
    }
}
