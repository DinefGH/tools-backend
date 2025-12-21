package com.dinef.toolsbackend.place;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import com.dinef.toolsbackend.graphql.NotFoundException;

@Controller
public class PlaceGraphQLController {

    private final PlaceBuildingRepository buildingRepository;
    private final PlaceRoomRepository roomRepository;
    private final PlaceCupboardRepository cupboardRepository;
    private final PlaceDrawerRepository drawerRepository;

    public PlaceGraphQLController(
            PlaceBuildingRepository buildingRepository,
            PlaceRoomRepository roomRepository,
            PlaceCupboardRepository cupboardRepository,
            PlaceDrawerRepository drawerRepository
    ) {
        this.buildingRepository = buildingRepository;
        this.roomRepository = roomRepository;
        this.cupboardRepository = cupboardRepository;
        this.drawerRepository = drawerRepository;
    }

    // ---------- Queries: Buildings ----------

    @QueryMapping
    public List<PlaceBuilding> buildings() {
        return buildingRepository.findAll();
    }

    @QueryMapping
    public PlaceBuilding building(@Argument Long id) {
        return buildingRepository.findById(id).orElse(null);
    }

    // ---------- Queries: Rooms ----------

    @QueryMapping(name = "rooms")
    public List<PlaceRoom> allRooms() {
        return roomRepository.findAll();
    }

    @QueryMapping
    public PlaceRoom room(@Argument Long id) {
        return roomRepository.findById(id).orElse(null);
    }

    @QueryMapping
    public List<PlaceRoom> roomsByBuilding(@Argument Long buildingId) {
        return roomRepository.findByBuildingId(buildingId);
    }

    // ---------- Queries: Cupboards ----------

    @QueryMapping(name = "cupboards")
    public List<PlaceCupboard> allCupboards() {
        return cupboardRepository.findAll();
    }

    @QueryMapping
    public PlaceCupboard cupboard(@Argument Long id) {
        return cupboardRepository.findById(id).orElse(null);
    }

    // ---------- Queries: Drawers ----------

    @QueryMapping(name = "drawers")
    public List<PlaceDrawer> allDrawers() {
        return drawerRepository.findAll();
    }

    @QueryMapping
    public PlaceDrawer drawer(@Argument Long id) {
        return drawerRepository.findById(id).orElse(null);
    }

    // ---------- Schema Mappings (Collections) ----------

    @SchemaMapping(typeName = "PlaceBuilding", field = "rooms")
    public List<PlaceRoom> rooms(PlaceBuilding building) {
        return roomRepository.findByBuildingId(building.getId());
    }

    @SchemaMapping(typeName = "PlaceRoom", field = "cupboards")
    public List<PlaceCupboard> cupboards(PlaceRoom room) {
        return cupboardRepository.findByRoomId(room.getId());
    }

    @SchemaMapping(typeName = "PlaceCupboard", field = "drawers")
    public List<PlaceDrawer> drawers(PlaceCupboard cupboard) {
        return drawerRepository.findByCupboardId(cupboard.getId());
    }

    // ---------- Schema Mappings (Parents) ----------

    @SchemaMapping(typeName = "PlaceRoom", field = "building")
    public PlaceBuilding buildingOfRoom(PlaceRoom room) {
        if (room.getBuilding() == null) return null;
        return buildingRepository.findById(room.getBuilding().getId()).orElse(null);
    }

    @SchemaMapping(typeName = "PlaceCupboard", field = "room")
    public PlaceRoom roomOfCupboard(PlaceCupboard cupboard) {
        if (cupboard.getRoom() == null) return null;
        return roomRepository.findById(cupboard.getRoom().getId()).orElse(null);
    }

    @SchemaMapping(typeName = "PlaceDrawer", field = "cupboard")
    public PlaceCupboard cupboardOfDrawer(PlaceDrawer drawer) {
        if (drawer.getCupboard() == null) return null;
        return cupboardRepository.findById(drawer.getCupboard().getId()).orElse(null);
    }

    // ---------- Inputs ----------

    public record BuildingInput(String name, String tag, String imageUrl) {}
    public record RoomInput(String name, String tag, String imageUrl, Long buildingId) {}
    public record CupboardInput(String name, String tag, String imageUrl, Long roomId) {}
    public record DrawerInput(String name, String tag, String imageUrl, Long cupboardId) {}

    // ---------- Mutations: Building ----------

    @MutationMapping
    public PlaceBuilding createBuilding(@Argument BuildingInput input) {
        var b = new PlaceBuilding();
        b.setName(input.name());
        b.setTag(input.tag());
        b.setImageUrl(input.imageUrl());
        return buildingRepository.save(b);
    }

    @MutationMapping
    public PlaceBuilding updateBuilding(@Argument Long id, @Argument BuildingInput input) {
        var b = buildingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Building not found: " + id));

        b.setName(input.name());
        b.setTag(input.tag());
        b.setImageUrl(input.imageUrl());
        return buildingRepository.save(b);
    }

    @MutationMapping
    public Boolean deleteBuilding(@Argument Long id) {
        if (!buildingRepository.existsById(id)) {
            throw new NotFoundException("Building not found: " + id);
        }
        buildingRepository.deleteById(id);
        return true;
    }

    // ---------- Mutations: Room ----------

    @MutationMapping
    public PlaceRoom createRoom(@Argument RoomInput input) {
        var building = buildingRepository.findById(input.buildingId())
                .orElseThrow(() -> new NotFoundException("Building not found: " + input.buildingId()));

        var r = new PlaceRoom();
        r.setName(input.name());
        r.setTag(input.tag());
        r.setImageUrl(input.imageUrl());
        r.setBuilding(building);
        return roomRepository.save(r);
    }

    @MutationMapping
    public PlaceRoom updateRoom(@Argument Long id, @Argument RoomInput input) {
        var r = roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Room not found: " + id));

        var building = buildingRepository.findById(input.buildingId())
                .orElseThrow(() -> new NotFoundException("Building not found: " + input.buildingId()));

        r.setName(input.name());
        r.setTag(input.tag());
        r.setImageUrl(input.imageUrl());
        r.setBuilding(building);
        return roomRepository.save(r);
    }

    @MutationMapping
    public Boolean deleteRoom(@Argument Long id) {
        if (!roomRepository.existsById(id)) {
            throw new NotFoundException("Room not found: " + id);
        }
        roomRepository.deleteById(id);
        return true;
    }

    // ---------- Mutations: Cupboard ----------

    @MutationMapping
    public PlaceCupboard createCupboard(@Argument CupboardInput input) {
        var room = roomRepository.findById(input.roomId())
                .orElseThrow(() -> new NotFoundException("Room not found: " + input.roomId()));

        var c = new PlaceCupboard();
        c.setName(input.name());
        c.setTag(input.tag());
        c.setImageUrl(input.imageUrl());
        c.setRoom(room);
        return cupboardRepository.save(c);
    }

    @MutationMapping
    public PlaceCupboard updateCupboard(@Argument Long id, @Argument CupboardInput input) {
        var c = cupboardRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cupboard not found: " + id));

        var room = roomRepository.findById(input.roomId())
                .orElseThrow(() -> new NotFoundException("Room not found: " + input.roomId()));

        c.setName(input.name());
        c.setTag(input.tag());
        c.setImageUrl(input.imageUrl());
        c.setRoom(room);
        return cupboardRepository.save(c);
    }

    @MutationMapping
    public Boolean deleteCupboard(@Argument Long id) {
        if (!cupboardRepository.existsById(id)) {
            throw new NotFoundException("Cupboard not found: " + id);
        }
        cupboardRepository.deleteById(id);
        return true;
    }

    // ---------- Mutations: Drawer ----------

    @MutationMapping
    public PlaceDrawer createDrawer(@Argument DrawerInput input) {
        var cupboard = cupboardRepository.findById(input.cupboardId())
                .orElseThrow(() -> new NotFoundException("Cupboard not found: " + input.cupboardId()));

        var d = new PlaceDrawer();
        d.setName(input.name());
        d.setTag(input.tag());
        d.setImageUrl(input.imageUrl());
        d.setCupboard(cupboard);
        return drawerRepository.save(d);
    }

    @MutationMapping
    public PlaceDrawer updateDrawer(@Argument Long id, @Argument DrawerInput input) {
        var d = drawerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Drawer not found: " + id));

        var cupboard = cupboardRepository.findById(input.cupboardId())
                .orElseThrow(() -> new NotFoundException("Cupboard not found: " + input.cupboardId()));

        d.setName(input.name());
        d.setTag(input.tag());
        d.setImageUrl(input.imageUrl());
        d.setCupboard(cupboard);
        return drawerRepository.save(d);
    }

    @MutationMapping
    public Boolean deleteDrawer(@Argument Long id) {
        if (!drawerRepository.existsById(id)) {
            throw new NotFoundException("Drawer not found: " + id);
        }
        drawerRepository.deleteById(id);
        return true;
    }
}
