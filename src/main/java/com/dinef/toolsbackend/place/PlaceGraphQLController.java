package com.dinef.toolsbackend.place;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

@Controller
public class PlaceGraphQLController {

    private final PlaceBuildingRepository buildingRepository;
    private final PlaceRoomRepository roomRepository;

    public PlaceGraphQLController(PlaceBuildingRepository buildingRepository,
                                  PlaceRoomRepository roomRepository) {
        this.buildingRepository = buildingRepository;
        this.roomRepository = roomRepository;
    }

    @QueryMapping
    public List<PlaceBuilding> buildings() {
        return buildingRepository.findAll();
    }

    @QueryMapping
    public PlaceBuilding building(@Argument Long id) {
        return buildingRepository.findById(id).orElse(null);
    }

    @SchemaMapping(typeName = "PlaceBuilding", field = "rooms")
    public List<PlaceRoom> rooms(PlaceBuilding building) {
        return roomRepository.findByBuildingId(building.getId());
    }
}