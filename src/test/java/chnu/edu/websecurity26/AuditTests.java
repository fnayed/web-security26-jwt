package chnu.edu.websecurity26;

import chnu.edu.websecurity26.security.JwtService;
import chnu.edu.websecurity26.user.User;
import chnu.edu.websecurity26.user.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The audit notes are written from the JWT of the request that touched the row,
 * which is what the Postman screenshots in screenshots/audit show.
 */
@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
class AuditTests {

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

    private JsonNode createItemAs(String username, String name) throws Exception {
        String payload = objectMapper.writeValueAsString(Map.of(
                "name", name, "description", "created by " + username));

        String created = mockMvc.perform(post("/api/v1/items")
                        .header("Authorization", bearer(username))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(created);
    }

    @Test
    void createdByIsTakenFromTheToken() throws Exception {
        JsonNode created = createItemAs("admin", "Headset");

        assertEquals("admin", created.get("createdBy").asText());
        assertEquals("admin", created.get("lastModifiedBy").asText());
        assertNotNull(created.get("createdDate").asText());
        assertEquals(0, created.get("version").asLong());
    }

    @Test
    void updateKeepsTheCreatorAndRecordsTheEditor() throws Exception {
        long id = createItemAs("admin", "Dock").get("id").asLong();

        String payload = objectMapper.writeValueAsString(Map.of(
                "name", "Dock", "description", "edited by superadmin"));

        mockMvc.perform(put("/api/v1/items/" + id)
                        .header("Authorization", bearer("superadmin"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.createdBy").value("admin"))
                .andExpect(jsonPath("$.lastModifiedBy").value("superadmin"))
                .andExpect(jsonPath("$.version").value(1));
    }

    @Test
    void auditNoteOfOneItemIsReadableByAnyAuthority() throws Exception {
        long id = createItemAs("admin", "Cable").get("id").asLong();

        mockMvc.perform(get("/api/v1/items/" + id + "/audit")
                        .header("Authorization", bearer("user")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.createdBy").value("admin"))
                .andExpect(jsonPath("$.name").value("Cable"));
    }

    @Test
    void auditNotesOfSeededRowsAreAttributedToSystem() throws Exception {
        String body = mockMvc.perform(get("/api/v1/items/audit")
                        .header("Authorization", bearer("superadmin")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        JsonNode notes = objectMapper.readTree(body);
        assertTrue(notes.size() >= 3);
        assertEquals("system", notes.get(0).get("createdBy").asText());
    }

    @Test
    void auditNotesAreNotReadableWithoutAToken() throws Exception {
        mockMvc.perform(get("/api/v1/items/audit"))
                .andExpect(status().isUnauthorized());
    }
}
