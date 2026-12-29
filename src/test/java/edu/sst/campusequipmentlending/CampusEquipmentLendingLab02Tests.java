package edu.sst.campusequipmentlending;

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
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class CampusEquipmentLendingLab02Tests {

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
    void sampleWorkflowAndAllLab02EndpointsWork() throws Exception {
        // Sample from Lab 02 spec: Media Lab Lending Desk
        MvcResult profileRes = mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": "Media Lab Lending Desk",
                                  "email": "media-desk@example.test",
                                  "equipmentSummary": "Camera and audio equipment",
                                  "supportedCategories": ["media"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.deskName").value("Media Lab Lending Desk"))
                .andExpect(jsonPath("$.email").value("media-desk@example.test"))
                .andExpect(jsonPath("$.supportedCategories", contains("media")))
                .andReturn();

        long profileId = objectMapper.readTree(profileRes.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate email -> 409 Conflict
        mockMvc.perform(post("/api/profiles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": "Other Desk",
                                  "email": "MEDIA-DESK@example.test",
                                  "equipmentSummary": "Audio gear",
                                  "supportedCategories": ["audio"]
                                }
                                """))
                .andExpect(status().isConflict());

        // Sample listing: Camera CAM-014
        MvcResult itemRes = mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetName": "Camera CAM-014",
                                  "description": "Mirrorless camera kit with battery and bag",
                                  "categories": ["camera"],
                                  "ownerId": %d
                                }
                                """.formatted(profileId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.assetName").value("Camera CAM-014"))
                .andExpect(jsonPath("$.ownerId").value(profileId))
                .andExpect(jsonPath("$.categories", contains("camera")))
                .andReturn();

        long itemId = objectMapper.readTree(itemRes.getResponse().getContentAsString()).get("id").asLong();

        // Unknown owner -> 404
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetName": "Tripod T-01",
                                  "description": "Carbon fiber tripod",
                                  "categories": ["camera"],
                                  "ownerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        // Mixed-case tag search and no-match search
        mockMvc.perform(get("/api/profiles/search").param("tag", "MEDIA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/listings/search").param("tag", "CaMeRa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/listings/search").param("tag", "drone"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Retrieve by owner (existing + unknown)
        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", profileId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(itemId));

        mockMvc.perform(get("/api/listings/by-owner/{ownerId}", 99999L))
                .andExpect(status().isNotFound());

        // PATCH one field preserves the rest; explicit null rejected (400)
        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "equipmentSummary": "Camera, lighting, and audio equipment"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deskName").value("Media Lab Lending Desk"))
                .andExpect(jsonPath("$.equipmentSummary").value("Camera, lighting, and audio equipment"))
                .andExpect(jsonPath("$.supportedCategories", contains("media")));

        mockMvc.perform(patch("/api/profiles/{id}", profileId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deskName": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        // PUT replaces full editable state
        mockMvc.perform(put("/api/listings/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "assetName": "Camera CAM-014 Pro",
                                  "description": "Mirrorless camera kit with dual batteries",
                                  "categories": ["camera", "video"],
                                  "ownerId": %d
                                }
                                """.formatted(profileId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assetName").value("Camera CAM-014 Pro"))
                .andExpect(jsonPath("$.categories", containsInAnyOrder("camera", "video")));
    }
}
