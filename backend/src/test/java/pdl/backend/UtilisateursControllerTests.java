package pdl.backend;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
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

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(OrderAnnotation.class)
public class UtilisateursControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    public void loginBeforeEachTest() throws Exception {
        this.mockMvc.perform(get("/login/admin/Lucas&KyrianBOSS"))
            .andExpect(status().isOk());
    }

    @AfterEach
    public void logoutAfterEachTest() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.post("/logout"))
            .andExpect(status().isOk())
            .andExpect(content().string("Déconnexion réussie."));
    }

    @Test
    @Order(1)
    public void getUtilisateurListShouldReturnSuccess() throws Exception {
        this.mockMvc.perform(get("/utilisateurs"))
            .andExpect(status().isOk());
    }

    @Test
    @Order(2)
    public void getUtilisateurShouldReturnNotFound() throws Exception {
        this.mockMvc.perform(get("/utilisateurs/0"))
            .andExpect(status().isNotFound());
    }

    @Test
    @Order(3)
    public void getUtilisateurShouldReturnSuccess() throws Exception {
        this.mockMvc.perform(get("/utilisateurs/1"))
            .andExpect(status().isOk());
    }

    @Test
    @Order(4)
    public void getUtilisateurListCheckTypeSuccess() throws Exception {
        this.mockMvc.perform(get("/utilisateurs"))
            .andExpect(status().isOk());
    }
	
    @Test
    @Order(5)
    public void deleteUtilisateurShouldReturnNotAcceptableWhenAdmin() throws Exception {
        this.mockMvc.perform(delete("/utilisateurs/1"))
            .andExpect(status().isNotAcceptable())
            .andExpect(content().string("You cannot destroy the admin account"));
    }

    @Test
    @Order(6)
    public void deleteUtilisateurShouldReturnNotFound() throws Exception {
        this.mockMvc.perform(delete("/utilisateurs/0"))
            .andExpect(status().isNotFound())
            .andExpect(content().string("This User doesn't find"));
    }

    @Test
    @Order(7)
    public void loginShouldReturnSuccessForValidCredentials() throws Exception {
        this.mockMvc.perform(get("/login/admin/Lucas&KyrianBOSS"))
            .andExpect(status().isOk());
    }

    @Test
    @Order(8)
    public void loginShouldReturnUnauthorizedForInvalidCredentials() throws Exception {
        this.mockMvc.perform(get("/login/admin/wrongPassword"))
            .andExpect(status().isUnauthorized())
            .andExpect(content().string("Utilisateur ou mot de passe incorrect."));
    }

    @Test
    @Order(9)
    public void logoutShouldReturnSuccess() throws Exception {
        this.mockMvc.perform(MockMvcRequestBuilders.post("/logout"))
            .andExpect(status().isOk());
    }
}
