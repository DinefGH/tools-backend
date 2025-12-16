package com.dinef.toolsbackend.tool;

import com.dinef.toolsbackend.place.PlaceBuilding;
import com.dinef.toolsbackend.place.PlaceBuildingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ToolGraphQLIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("toolsdb_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void configureDataSource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    @LocalServerPort
    int port;

    private GraphQlTester graphQlTester;

    @Autowired
    private PlaceBuildingRepository buildingRepository;

    @Autowired
    private ToolRepository toolRepository;

    @BeforeEach
    void setUpTester() {
        WebTestClient client = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port + "/graphql")
                .build();

        this.graphQlTester = HttpGraphQlTester.create(client);
    }

    @Test
    void createToolMutation_createsToolWithBuilding() {
        // given - ein Building in der DB
        PlaceBuilding building = new PlaceBuilding();
        building.setName("Grandpa's House");
        building.setTag("main");

        PlaceBuilding savedBuilding = buildingRepository.save(building);

        String mutation = """
            mutation ($input: CreateToolInput!) {
              createTool(input: $input) {
                id
                toolName
                tag
                imageUrl
                building {
                  id
                  name
                }
              }
            }
            """;

        Map<String, Object> input = Map.of(
                "toolName", "Hammer",
                "tag", "favorite",
                "imageUrl", "/images/tools/hammer.jpg",
                "buildingId", savedBuilding.getId()
        );

        // when
        GraphQlTester.Response response = graphQlTester.document(mutation)
                .variable("input", input)
                .execute();

        // then - Antwort prüfen
        response.path("createTool.toolName").entity(String.class).isEqualTo("Hammer");
        response.path("createTool.tag").entity(String.class).isEqualTo("favorite");
        response.path("createTool.building.name").entity(String.class).isEqualTo("Grandpa's House");

        assertThat(toolRepository.findAll())
                .hasSize(1)
                .first()
                .satisfies(saved -> {
                    assertThat(saved.getToolName()).isEqualTo("Hammer");
                    assertThat(saved.getBuilding().getId()).isEqualTo(savedBuilding.getId());
                });
    }


    void updateToolMutation_updatesFields() {
        // given: ein Tool anlegen (über createTool Mutation)
        String createMutation = """
        mutation ($input: CreateToolInput!) {
          createTool(input: $input) { id toolName tag imageUrl }
        }
        """;

        Map<String, Object> createInput = Map.of(
                "toolName", "Hammer",
                "tag", "favorite",
                "imageUrl", "/images/tools/hammer.jpg"
        );

        Long toolId = graphQlTester.document(createMutation)
                .variable("input", createInput)
                .execute()
                .path("createTool.id")
                .entity(Long.class)
                .get();

        // when: updateTool Mutation
        String updateMutation = """
        mutation ($id: ID!, $input: UpdateToolInput!) {
          updateTool(id: $id, input: $input) {
            id
            toolName
            tag
            imageUrl
          }
        }
        """;

        Map<String, Object> updateInput = Map.of(
                "toolName", "Akkuschrauber",
                "tag", "Bosch"
        );

        GraphQlTester.Response response = graphQlTester.document(updateMutation)
                .variable("id", toolId)
                .variable("input", updateInput)
                .execute();

        // then: Response prüfen
        response.path("updateTool.toolName").entity(String.class).isEqualTo("Akkuschrauber");
        response.path("updateTool.tag").entity(String.class).isEqualTo("Bosch");
        response.path("updateTool.imageUrl").entity(String.class).isEqualTo("/images/tools/hammer.jpg"); // bleibt gleich

        // und DB prüfen
        Tool saved = toolRepository.findById(toolId).orElseThrow();
        assertThat(saved.getToolName()).isEqualTo("Akkuschrauber");
        assertThat(saved.getTag()).isEqualTo("Bosch");
        assertThat(saved.getImageUrl()).isEqualTo("/images/tools/hammer.jpg");
    }

    @Test
    void deleteToolMutation_deletesTool() {
        // given: Tool anlegen
        String createMutation = """
        mutation ($input: CreateToolInput!) {
          createTool(input: $input) { id }
        }
        """;

        Map<String, Object> createInput = Map.of(
                "toolName", "Zange",
                "tag", "handtool",
                "imageUrl", "/images/tools/pliers.jpg"
        );

        Long toolId = graphQlTester.document(createMutation)
                .variable("input", createInput)
                .execute()
                .path("createTool.id")
                .entity(Long.class)
                .get();

        assertThat(toolRepository.existsById(toolId)).isTrue();

        // when: deleteTool Mutation
        String deleteMutation = """
        mutation ($id: ID!) {
          deleteTool(id: $id)
        }
        """;

        GraphQlTester.Response response = graphQlTester.document(deleteMutation)
                .variable("id", toolId)
                .execute();

        // then: Response + DB prüfen
        response.path("deleteTool").entity(Boolean.class).isEqualTo(true);
        assertThat(toolRepository.existsById(toolId)).isFalse();
    }

    @Test
    void updateToolMutation_withUnknownId_returnsGraphQlError() {
        String updateMutation = """
        mutation ($id: ID!, $input: UpdateToolInput!) {
          updateTool(id: $id, input: $input) {
            id
          }
        }
        """;

        graphQlTester.document(updateMutation)
                .variable("id", 999999)
                .variable("input", Map.of("toolName", "DoesNotMatter"))
                .execute()
                .errors()
                .satisfy(errors -> {
                    // minimal stabil: es MUSS einen Fehler geben
                    assertThat(errors).isNotEmpty();

                    // optional: message prüfen (wird mit Exception-Handler dann stabiler)
                    assertThat(errors.getFirst().getMessage()).contains("Tool not found");
                });
    }


    @Test
    void deleteToolMutation_withUnknownId_returnsNotFound() {
        String deleteMutation = """
        mutation ($id: ID!) {
          deleteTool(id: $id)
        }
        """;

        graphQlTester.document(deleteMutation)
                .variable("id", 999999)
                .execute()
                .errors()
                .satisfy(errors -> {
                    assertThat(errors).isNotEmpty();
                    assertThat(errors.getFirst().getExtensions())
                            .containsEntry("code", "NOT_FOUND");
                });
    }


    @Test
    void updateToolMutation_withUnknownBuildingId_returnsNotFound() {
        // given: ein Tool anlegen (ohne building)
        String createMutation = """
        mutation ($input: CreateToolInput!) {
          createTool(input: $input) { id }
        }
        """;

        Long toolId = graphQlTester.document(createMutation)
                .variable("input", Map.of(
                        "toolName", "Hammer",
                        "tag", "favorite",
                        "imageUrl", "/images/tools/hammer.jpg"
                ))
                .execute()
                .path("createTool.id")
                .entity(Long.class)
                .get();

        // when: updateTool mit buildingId die es nicht gibt
        String updateMutation = """
        mutation ($id: ID!, $input: UpdateToolInput!) {
          updateTool(id: $id, input: $input) { id }
        }
        """;

        graphQlTester.document(updateMutation)
                .variable("id", toolId)
                .variable("input", Map.of("buildingId", 999999))
                .execute()
                .errors()
                .satisfy(errors -> {
                    assertThat(errors).isNotEmpty();
                    assertThat(errors.getFirst().getExtensions())
                            .containsEntry("code", "NOT_FOUND");
                });
    }
}
