package com.dinef.toolsbackend.tool;

import java.util.List;

import com.dinef.toolsbackend.graphql.NotFoundException;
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

@Service
@Transactional
public class ToolService {

    private final ToolRepository toolRepository;
    private final PlaceBuildingRepository buildingRepository;
    private final PlaceRoomRepository roomRepository;
    private final PlaceCupboardRepository cupboardRepository;
    private final PlaceDrawerRepository drawerRepository;

    public ToolService(
            ToolRepository toolRepository,
            PlaceBuildingRepository buildingRepository,
            PlaceRoomRepository roomRepository,
            PlaceCupboardRepository cupboardRepository,
            PlaceDrawerRepository drawerRepository
    ) {
        this.toolRepository = toolRepository;
        this.buildingRepository = buildingRepository;
        this.roomRepository = roomRepository;
        this.cupboardRepository = cupboardRepository;
        this.drawerRepository = drawerRepository;
    }

    public List<Tool> getTools() {
        return toolRepository.findAll();
    }

    public Tool createTool(ToolInput input) {
        // Schema hat toolName: String! -> sollte immer kommen
        Tool tool = new Tool();
        tool.setToolName(input.toolName());
        tool.setTag(input.tag());
        tool.setImageUrl(input.imageUrl());

        applyLocation(tool, input);

        return toolRepository.save(tool);
    }

    public Tool updateTool(Long id, ToolInput input) {
        Tool tool = toolRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tool not found: " + id));

        // weil ToolInput.toolName bei dir String! ist, kommt es immer
        tool.setToolName(input.toolName());

        tool.setTag(input.tag());
        tool.setImageUrl(input.imageUrl());

        applyLocation(tool, input);

        return toolRepository.save(tool);
    }

    public void deleteTool(Long id) {
        if (!toolRepository.existsById(id)) {
            throw new NotFoundException("Tool not found: " + id);
        }
        toolRepository.deleteById(id);
    }

    private void applyLocation(Tool tool, ToolInput input) {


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
    }

    public record ToolInput(
            String toolName,
            String tag,
            String imageUrl,
            Long buildingId,
            Long roomId,
            Long cupboardId,
            Long drawerId
    ) {}
}
