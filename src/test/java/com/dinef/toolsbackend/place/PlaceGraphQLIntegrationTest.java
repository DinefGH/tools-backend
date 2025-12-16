package com.dinef.toolsbackend.place;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class PlaceGraphQLIntegrationTest {

    @LocalServerPort
    int port;

    private GraphQlTester graphQlTester;

    @Autowired
    private PlaceBuildingRepository buildingRepository;

    @Autowired
    private PlaceRoomRepository roomRepository;

    @BeforeEach
    void setup() {
        WebTestClient client = WebTestClient.bindToServer()
                .baseUrl("http://localhost:" + port + "/graphql")
                .build();

        this.graphQlTester = HttpGraphQlTester.create(client);

        // DB leeren, damit der Test deterministisch ist (optional, falls nötig)
        roomRepository.deleteAll();
        buildingRepository.deleteAll();
    }

    @Test
    void buildingsQuery_returnsBuildingsWithRooms() {
        // given – ein Building mit einem Room
        PlaceBuilding building = new PlaceBuilding();
        building.setName("Grandpa's House");
        building.setTag("main");
        PlaceBuilding savedBuilding = buildingRepository.save(building);

        PlaceRoom room = new PlaceRoom();
        room.setName("Basement");
        room.setTag("tools");
        room.setBuilding(savedBuilding);
        roomRepository.save(room);

        String query = """
        query {
          buildings {
            id
            name
            tag
            rooms {
              id
              name
              tag
            }
          }
        }
        """;

        // when
        GraphQlTester.Response response = graphQlTester.document(query).execute();

        // then – GraphQL Antwort prüfen
        List<String> buildingNames = response.path("buildings[*].name")
                .entityList(String.class)
                .get();   // <-- wichtig

        assertThat(buildingNames).containsExactly("Grandpa's House");

        List<String> roomNames = response.path("buildings[0].rooms[*].name")
                .entityList(String.class)
                .get();   // <-- wichtig

        assertThat(roomNames).containsExactly("Basement");
    }
}
