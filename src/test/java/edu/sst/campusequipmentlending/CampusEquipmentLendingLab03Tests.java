package edu.sst.campusequipmentlending;

import edu.sst.campusequipmentlending.exception.GlobalExceptionHandler;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class CampusEquipmentLendingLab03Tests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private EquipmentItemRepository equipmentItemRepository;

    @Autowired
    private LendingDeskProfileRepository profileRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        equipmentItemRepository.deleteAll();
        profileRepository.deleteAll();
    }

    @AfterEach
    void cleanup() {
        equipmentItemRepository.deleteAll();
        profileRepository.deleteAll();
    }

    @Test
    void validationRulesAndPatchSemanticsWork() throws Exception {
        // Invalid create payload -> 400 with ErrorResponse & field errors
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": " A ",
                                  "email": "not-an-email",
                                  "equipmentSummary": "abc",
                                  "supportedCategories": ["  "]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/profiles"))
                .andExpect(jsonPath("$.errors.deskName").isNotEmpty())
                .andExpect(jsonPath("$.errors.email").isNotEmpty())
                .andExpect(jsonPath("$.errors.equipmentSummary").isNotEmpty());

        // Valid profile creation
        MvcResult profileRes = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": "Media Lab Lending Desk",
                                  "email": "media-desk@example.test",
                                  "equipmentSummary": "Camera and audio equipment",
                                  "supportedCategories": ["media", "audio"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long profileId = objectMapper.readTree(profileRes.getResponse().getContentAsString()).get("id").asLong();

        // Empty PATCH {} is a valid no-op
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deskName").value("Media Lab Lending Desk"))
                .andExpect(jsonPath("$.supportedCategories", containsInAnyOrder("media", "audio")));

        // Explicit null on required field in PATCH -> 400
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "deskName": null }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", aMapWithSize(0)));

        // [] clears tags in PATCH
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "supportedCategories": [] }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.supportedCategories", hasSize(0)));

        // Invalid path ID, paging, and tag params -> 400
        mockMvc.perform(get("/api/profiles/{id}", 0))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/profiles").param("page", "-1").param("size", "200"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/profiles/search").param("tag", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Malformed JSON and wrong parameter type -> 400
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(get("/api/profiles/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Missing query parameter -> 400
        mockMvc.perform(get("/api/listings/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        // Framework HTTP errors preserved (405 Method Not Allowed, 415 Unsupported Media Type)
        mockMvc.perform(delete("/api/profiles"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));

        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("plain text"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415));
    }

    @Test
    void allFivePaginatedRoutesAndDomainErrorsWork() throws Exception {
        long desk1 = createProfile("Media Lab Desk", "media@example.test", "Camera and audio gear", "media", "camera");
        long desk2 = createProfile("Robotics Desk", "robotics@example.test", "Sensors and microcontrollers", "robotics", "camera");

        createListing("Camera CAM-014", "Mirrorless camera kit with battery", desk1, "camera");
        createListing("Camera CAM-015", "Cinema camera body with cage", desk1, "camera", "video");
        createListing("Mic MIC-009", "Shotgun microphone with boom pole", desk1, "audio");

        // Duplicate email -> 409
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": "Dup Desk",
                                  "email": "MEDIA@example.test",
                                  "equipmentSummary": "Duplicate email check",
                                  "supportedCategories": ["media"]
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.errors", aMapWithSize(0)));

        // 1. GET /api/profiles paginated
        mockMvc.perform(get("/api/profiles").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(desk1))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));

        // 2. GET /api/profiles/search paginated
        mockMvc.perform(get("/api/profiles/search").param("tag", "CAMERA").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2));

        // 3. GET /api/listings paginated
        mockMvc.perform(get("/api/listings").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(true));

        // 4. GET /api/listings/search?tag=camera paginated
        mockMvc.perform(get("/api/listings/search").param("tag", "camera").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2));

        // 5. GET /api/listings/by-owner/{ownerId} paginated
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", desk1).param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));

        // Out-of-range page with matches -> 200 empty content with correct totals
        mockMvc.perform(get("/api/listings").param("page", "5").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(1));

        // No matches -> totalElements 0, totalPages 0, first true, last true
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", desk2).param("page", "1").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));

        // Unknown owner & unknown listing -> 404
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 99999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(get("/api/listings/{id}", 99999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void catchAllReturnsSafe500ErrorResponse() throws Exception {
        MockMvc standalone = MockMvcBuilders
                .standaloneSetup(new SimulatedFailureController())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        standalone.perform(get("/test/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Internal server error"))
                .andExpect(jsonPath("$.path").value("/test/boom"))
                .andExpect(jsonPath("$.errors", aMapWithSize(0)));
    }

    @RestController
    static class SimulatedFailureController {
        @GetMapping("/test/boom")
        String boom() {
            throw new RuntimeException("Simulated unexpected failure");
        }
    }

    private long createProfile(String name, String email, String summary, String... tags) throws Exception {
        String payload = objectMapper.writeValueAsString(new ProfilePayload(name, email, summary, tags));
        MvcResult res = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private void createListing(String assetName, String desc, long ownerId, String... tags) throws Exception {
        String payload = objectMapper.writeValueAsString(new ListingPayload(assetName, desc, ownerId, tags));
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());
    }

    record ProfilePayload(String deskName, String email, String equipmentSummary, String[] supportedCategories) {}
    record ListingPayload(String assetName, String description, Long ownerId, String[] categories) {}
}
