package chnu.edu.websecurity26;

import chnu.edu.websecurity26.user.User;
import chnu.edu.websecurity26.user.UserRepository;
import chnu.edu.websecurity26.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Access matrix verified with real JWT tokens: the same ten cases that are
 * captured as Postman screenshots in the screenshots folder.
 */
@SpringBootTest
@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
class AccessTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
    }

    private String bearer(String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        return "Bearer " + jwtService.generateToken(user);
    }

    @Test
    void authenticateReturnsTokenWithAuthorities() throws Exception {
        String payload = objectMapper.writeValueAsString(java.util.Map.of(
                "username", "admin", "password", "admin"));

        mockMvc.perform(post("/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.authorities[?(@ == 'item:write')]").exists());
    }

    @Test
    void authenticateWithWrongPasswordReturns401() throws Exception {
        String payload = objectMapper.writeValueAsString(java.util.Map.of(
                "username", "admin", "password", "wrong-password"));

        mockMvc.perform(post("/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requestWithoutTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/items"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    void requestWithMalformedTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/items").header("Authorization", "Bearer broken.token.value"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userTokenReadsItems() throws Exception {
        mockMvc.perform(get("/api/v1/items").header("Authorization", bearer("user")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").exists());
    }

    @Test
    void userTokenOnUserRouteIsOk() throws Exception {
        mockMvc.perform(get("/api/v1/items/hello/user").header("Authorization", bearer("user")))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello User!"));
    }

    @Test
    void userTokenOnAdminRouteIsForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/items/hello/admin").header("Authorization", bearer("user")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Forbidden"));
    }

    @Test
    void adminTokenOnAdminRouteIsOk() throws Exception {
        mockMvc.perform(get("/api/v1/items/hello/admin").header("Authorization", bearer("admin")))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello Admin!"));
    }

    @Test
    void userTokenCannotCreateItem() throws Exception {
        String payload = objectMapper.writeValueAsString(java.util.Map.of(
                "name", "Mouse", "description", "Logitech MX Master"));

        mockMvc.perform(post("/api/v1/items")
                        .header("Authorization", bearer("user"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminTokenCreatesItemButCannotDelete() throws Exception {
        String payload = objectMapper.writeValueAsString(java.util.Map.of(
                "name", "Mouse", "description", "Logitech MX Master"));

        String created = mockMvc.perform(post("/api/v1/items")
                        .header("Authorization", bearer("admin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        assertNotNull(created);
        Long id = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(delete("/api/v1/items/" + id).header("Authorization", bearer("admin")))
                .andExpect(status().isForbidden());
    }

    @Test
    void superadminTokenDeletesItemAndListsUsers() throws Exception {
        String payload = objectMapper.writeValueAsString(java.util.Map.of(
                "name", "Dock", "description", "ThinkPad USB-C dock"));

        String created = mockMvc.perform(post("/api/v1/items")
                        .header("Authorization", bearer("superadmin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(delete("/api/v1/items/" + id).header("Authorization", bearer("superadmin")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/admin/users").header("Authorization", bearer("superadmin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").exists());
    }

    @Test
    void adminTokenCannotListUsers() throws Exception {
        mockMvc.perform(get("/api/v1/admin/users").header("Authorization", bearer("admin")))
                .andExpect(status().isForbidden());
    }
}
