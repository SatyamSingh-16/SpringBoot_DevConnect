package com.devconnect.DevConnect;

import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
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
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class DevConnectApiIntegrationTests {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        cleanDatabase();
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    private void cleanDatabase() {
        projectRepository.deleteAll();
        developerRepository.deleteAll();
        skillRepository.deleteAll();
    }

    @Test
    void developerModuleEndToEndCrudSearchAndConflicts() throws Exception {
        String createPayload = """
                {
                  "name": "Aarav Sharma",
                  "email": "aarav@example.com",
                  "phoneNumber": "+91-9876543210",
                  "bio": "Backend Java developer",
                  "city": "Bengaluru",
                  "skills": ["Java", "Spring Boot", "java"],
                  "yearsOfExperience": 3.5,
                  "githubUrl": "https://github.com/aarav",
                  "linkedInUrl": "https://linkedin.com/in/aarav"
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Aarav Sharma"))
                .andExpect(jsonPath("$.email").value("aarav@example.com"))
                .andExpect(jsonPath("$.skills", hasSize(2)))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Java", "Spring Boot")))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.joinedProjects").doesNotExist())
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long devId = createdNode.get("id").asLong();

        // Duplicate email -> 409 Conflict
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Another Dev",
                                  "email": "AARAV@example.com",
                                  "phoneNumber": "+91-9999999999",
                                  "bio": "Test"
                                }
                                """))
                .andExpect(status().isConflict());

        // Duplicate phone -> 409 Conflict
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Another Dev",
                                  "email": "other@example.com",
                                  "phoneNumber": "+91-9876543210",
                                  "bio": "Test"
                                }
                                """))
                .andExpect(status().isConflict());

        // Retrieve by ID & unknown ID
        mockMvc.perform(get("/api/v1/developers/{id}", devId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(devId))
                .andExpect(jsonPath("$.city").value("Bengaluru"));

        mockMvc.perform(get("/api/v1/developers/{id}", 99999L))
                .andExpect(status().isNotFound());

        // List all
        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Skill search (case-insensitive match + non-matching)
        mockMvc.perform(get("/api/v1/developers/search").param("skill", "spring boot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(devId));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Rust"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Full update (PUT) clears omitted optional fields
        mockMvc.perform(put("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Aarav S.",
                                  "email": "aarav.new@example.com",
                                  "phoneNumber": "+91-9876543210",
                                  "bio": "Senior Java Engineer",
                                  "skills": ["Java", "PostgreSQL"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(devId))
                .andExpect(jsonPath("$.name").value("Aarav S."))
                .andExpect(jsonPath("$.city").value(nullValue()))
                .andExpect(jsonPath("$.githubUrl").value(nullValue()))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Java", "PostgreSQL")))
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());

        // Partial update (PATCH): omitted fields stay unchanged, explicit null clears optional field
        mockMvc.perform(patch("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "city": "Pune",
                                  "yearsOfExperience": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Aarav S."))
                .andExpect(jsonPath("$.email").value("aarav.new@example.com"))
                .andExpect(jsonPath("$.city").value("Pune"))
                .andExpect(jsonPath("$.yearsOfExperience").value(nullValue()))
                .andExpect(jsonPath("$.skills", containsInAnyOrder("Java", "PostgreSQL")));

        // PATCH with explicit null on required field -> 400 Bad Request
        mockMvc.perform(patch("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": null
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void projectModuleEndToEndCrudSearchRelationshipsAndConflicts() throws Exception {
        long ownerId = createDeveloper("Owner Dev", "owner@example.com", "+91-9000000001");
        long memberId = createDeveloper("Member Dev", "member@example.com", "+91-9000000002");

        String createProjectPayload = """
                {
                  "projectTitle": "DevConnect API",
                  "projectDescription": "Developer collaboration platform",
                  "ownerId": %d,
                  "techStack": ["Java", "Spring Boot", "PostgreSQL"],
                  "gitHubUrl": "https://github.com/org/devconnect",
                  "members": [
                    { "developerId": %d, "role": "ADMIN" },
                    { "developerId": %d, "role": "MEMBER" }
                  ]
                }
                """.formatted(ownerId, ownerId, memberId);

        MvcResult createResult = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createProjectPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").isNumber())
                .andExpect(jsonPath("$.projectTitle").value("DevConnect API"))
                .andExpect(jsonPath("$.owner.id").value(ownerId))
                .andExpect(jsonPath("$.owner.name").value("Owner Dev"))
                .andExpect(jsonPath("$.members", hasSize(2)))
                .andExpect(jsonPath("$.techStack", containsInAnyOrder("Java", "Spring Boot", "PostgreSQL")))
                .andExpect(jsonPath("$.projectCreatedAt").isNotEmpty())
                .andReturn();

        long projectId = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("projectId").asLong();

        // Unknown owner -> 404 Not Found
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "Orphan Project",
                                  "projectDescription": "No owner",
                                  "ownerId": 99999
                                }
                                """))
                .andExpect(status().isNotFound());

        // Duplicate project title for same owner -> 409 Conflict
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "devconnect api",
                                  "projectDescription": "Duplicate title",
                                  "ownerId": %d
                                }
                                """.formatted(ownerId)))
                .andExpect(status().isConflict());

        // Duplicate gitHubUrl -> 409 Conflict
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "Different Title",
                                  "projectDescription": "Duplicate repo",
                                  "ownerId": %d,
                                  "gitHubUrl": "https://github.com/org/devconnect"
                                }
                                """.formatted(ownerId)))
                .andExpect(status().isConflict());

        // Retrieve by ID & unknown ID
        mockMvc.perform(get("/api/v1/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(projectId));

        mockMvc.perform(get("/api/v1/projects/{id}", 99999L))
                .andExpect(status().isNotFound());

        // Projects by developer ID (distinct even when developer is both owner and member)
        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projectId").value(projectId));

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", memberId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].projectId").value(projectId));

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", 99999L))
                .andExpect(status().isNotFound());

        // Skill search (matching & non-matching)
        mockMvc.perform(get("/api/v1/projects/search").param("skill", "postgresql"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Kotlin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Full update (PUT) changes title, techStack, members, clears omitted gitHubUrl
        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "DevConnect v2",
                                  "projectDescription": "Updated platform",
                                  "ownerId": %d,
                                  "techStack": ["Java"],
                                  "members": [
                                    { "developerId": %d, "role": "MENTOR" }
                                  ]
                                }
                                """.formatted(ownerId, memberId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("DevConnect v2"))
                .andExpect(jsonPath("$.gitHubUrl").value(nullValue()))
                .andExpect(jsonPath("$.techStack", contains("Java")))
                .andExpect(jsonPath("$.members", hasSize(1)))
                .andExpect(jsonPath("$.members[0].role").value("MENTOR"));

        // Partial update (PATCH): keeps techStack & members unchanged when omitted
        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectDescription": "Patched description",
                                  "gitHubUrl": "https://github.com/org/devconnect-v2"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("DevConnect v2"))
                .andExpect(jsonPath("$.projectDescription").value("Patched description"))
                .andExpect(jsonPath("$.gitHubUrl").value("https://github.com/org/devconnect-v2"))
                .andExpect(jsonPath("$.techStack", contains("Java")))
                .andExpect(jsonPath("$.members", hasSize(1)));
    }

    private long createDeveloper(String name, String email, String phone) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "email": "%s",
                                  "phoneNumber": "%s",
                                  "bio": "Software Developer",
                                  "skills": ["Java"]
                                }
                                """.formatted(name, email, phone)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
