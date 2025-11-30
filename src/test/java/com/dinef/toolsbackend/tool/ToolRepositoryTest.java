package com.dinef.toolsbackend.tool;

import com.dinef.toolsbackend.place.PlaceBuilding;
import com.dinef.toolsbackend.place.PlaceBuildingRepository;
import com.dinef.toolsbackend.place.PlaceCupboard;
import com.dinef.toolsbackend.place.PlaceCupboardRepository;
import com.dinef.toolsbackend.place.PlaceDrawer;
import com.dinef.toolsbackend.place.PlaceDrawerRepository;
import com.dinef.toolsbackend.place.PlaceRoom;
import com.dinef.toolsbackend.place.PlaceRoomRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
@ActiveProfiles("test")
// very important: DO NOT replace our Testcontainers DB with an in-memory DB
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ToolRepositoryTest {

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
        // optional but avoids any guessing:
        registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");
    }

    @Autowired
    private ToolRepository toolRepository;

    @Autowired
    private PlaceBuildingRepository buildingRepository;

    @Autowired
    private PlaceRoomRepository roomRepository;

    @Autowired
    private PlaceCupboardRepository cupboardRepository;

    @Autowired
    private PlaceDrawerRepository drawerRepository;

    @Test
    void saveAndLoadToolWithLocationHierarchy() {
        // given - a location tree
        PlaceBuilding building = new PlaceBuilding();
        building.setName("Grandpa's House");
        building.setTag("main");
        building = buildingRepository.save(building);

        PlaceRoom room = new PlaceRoom();
        room.setName("Basement");
        room.setTag("tools");
        room.setBuilding(building);
        room = roomRepository.save(room);

        PlaceCupboard cupboard = new PlaceCupboard();
        cupboard.setName("Shelf A");
        cupboard.setTag("wood");
        cupboard.setRoom(room);
        cupboard = cupboardRepository.save(cupboard);

        PlaceDrawer drawer = new PlaceDrawer();
        drawer.setName("Drawer 1");
        drawer.setTag("screws");
        drawer.setCupboard(cupboard);
        drawer = drawerRepository.save(drawer);

        Tool tool = new Tool();
        tool.setToolName("Hammer");
        tool.setTag("favorite");
        tool.setBuilding(building);
        tool.setRoom(room);
        tool.setCupboard(cupboard);
        tool.setDrawer(drawer);

        toolRepository.save(tool);

        // when
        List<Tool> tools = toolRepository.findAll();

        // then
        assertThat(tools).hasSize(1);
        Tool loaded = tools.get(0);

        assertThat(loaded.getToolName()).isEqualTo("Hammer");
        assertThat(loaded.getBuilding().getName()).isEqualTo("Grandpa's House");
        assertThat(loaded.getRoom().getName()).isEqualTo("Basement");
        assertThat(loaded.getCupboard().getName()).isEqualTo("Shelf A");
        assertThat(loaded.getDrawer().getName()).isEqualTo("Drawer 1");
    }

    @Test
    void saveToolWithImageUrl() {
        // given - a building and a tool with an image
        PlaceBuilding building = new PlaceBuilding();
        building.setName("Little Shelter");
        building.setTag("shelter");
        building = buildingRepository.save(building);

        Tool tool = new Tool();
        tool.setToolName("Small Saw");
        tool.setBuilding(building);
        tool.setImageUrl("/images/tools/small-saw.jpg");

        toolRepository.save(tool);

        // when
        List<Tool> tools = toolRepository.findAll();

        // then
        assertThat(tools).hasSize(1);
        Tool loaded = tools.get(0);

        assertThat(loaded.getToolName()).isEqualTo("Small Saw");
        assertThat(loaded.getImageUrl()).isEqualTo("/images/tools/small-saw.jpg");
    }
}
