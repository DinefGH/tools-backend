package com.dinef.toolsbackend.tool;

import com.dinef.toolsbackend.place.PlaceBuilding;
import com.dinef.toolsbackend.place.PlaceBuildingRepository;
import com.dinef.toolsbackend.place.PlaceCupboard;
import com.dinef.toolsbackend.place.PlaceCupboardRepository;
import com.dinef.toolsbackend.place.PlaceDrawer;
import com.dinef.toolsbackend.place.PlaceDrawerRepository;
import com.dinef.toolsbackend.place.PlaceRoom;
import com.dinef.toolsbackend.place.PlaceRoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dinef.toolsbackend.graphql.NotFoundException;

@Service
@Transactional
public class ToolService {

    private final ToolRepository toolRepository;
    private final PlaceBuildingRepository buildingRepository;
    private final PlaceRoomRepository roomRepository;
    private final PlaceCupboardRepository cupboardRepository;
    private final PlaceDrawerRepository drawerRepository;

    public ToolService(ToolRepository toolRepository,
                       PlaceBuildingRepository buildingRepository,
                       PlaceRoomRepository roomRepository,
                       PlaceCupboardRepository cupboardRepository,
                       PlaceDrawerRepository drawerRepository) {
        this.toolRepository = toolRepository;
        this.buildingRepository = buildingRepository;
        this.roomRepository = roomRepository;
        this.cupboardRepository = cupboardRepository;
        this.drawerRepository = drawerRepository;
    }

    public Tool createTool(CreateToolInput input) {
        Tool tool = new Tool();
        tool.setToolName(input.toolName());
        tool.setTag(input.tag());
        tool.setImageUrl(input.imageUrl());

        if (input.buildingId() != null) {
            PlaceBuilding building = buildingRepository.findById(input.buildingId())
                    .orElseThrow(() -> new NotFoundException("Building not found: " + input.buildingId()));
            tool.setBuilding(building);
        }

        if (input.roomId() != null) {
            PlaceRoom room = roomRepository.findById(input.roomId())
                    .orElseThrow(() -> new NotFoundException("Room not found: " + input.roomId()));
            tool.setRoom(room);
        }

        if (input.cupboardId() != null) {
            PlaceCupboard cupboard = cupboardRepository.findById(input.cupboardId())
                    .orElseThrow(() -> new NotFoundException("Cupboard not found: " + input.cupboardId()));
            tool.setCupboard(cupboard);
        }

        if (input.drawerId() != null) {
            PlaceDrawer drawer = drawerRepository.findById(input.drawerId())
                    .orElseThrow(() -> new NotFoundException("Drawer not found: " + input.drawerId()));
            tool.setDrawer(drawer);
        }

        return toolRepository.save(tool);
    }


    public Tool updateTool(Long id, UpdateToolInput input) {
        Tool tool = toolRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tool not found: " + id));

        if (input.toolName() != null) tool.setToolName(input.toolName());
        if (input.tag() != null) tool.setTag(input.tag());
        if (input.imageUrl() != null) tool.setImageUrl(input.imageUrl());

        if (input.buildingId() != null) {
            tool.setBuilding(
                    buildingRepository.findById(input.buildingId())
                            .orElseThrow(() -> new NotFoundException("Building not found: " + input.buildingId()))            );
        }

        if (input.roomId() != null) {
            tool.setRoom(
                    roomRepository.findById(input.roomId())
                            .orElseThrow(() -> new NotFoundException("Room not found: " + input.roomId()))
            );
        }

        if (input.cupboardId() != null) {
            tool.setCupboard(
                    cupboardRepository.findById(input.cupboardId())
                            .orElseThrow(() -> new NotFoundException("Cupboard not found: " + input.cupboardId()))
            );
        }

        if (input.drawerId() != null) {
            tool.setDrawer(
                    drawerRepository.findById(input.drawerId())
                            .orElseThrow(() -> new NotFoundException("Drawer not found: " + input.drawerId()))
            );
        }

        return toolRepository.save(tool);
    }

    public record UpdateToolInput(
            String toolName,
            String tag,
            String imageUrl,
            Long buildingId,
            Long roomId,
            Long cupboardId,
            Long drawerId
    ) {}


    public void deleteTool(Long id) {
        if (!toolRepository.existsById(id)) {
            throw new NotFoundException("Tool not found: " + id);
        }
        toolRepository.deleteById(id);
    }

    // Record wird gleich im Controller definiert, wir nutzen ihn hier nur.
    public record CreateToolInput(
            String toolName,
            String tag,
            String imageUrl,
            Long buildingId,
            Long roomId,
            Long cupboardId,
            Long drawerId
    ) {}
}
