package com.dinef.toolsbackend.tool;

import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import com.dinef.toolsbackend.place.PlaceDrawer;

@Controller
public class ToolGraphQLController {

    private final ToolService toolService;
    private final ToolRepository toolRepository;

    public ToolGraphQLController(ToolService toolService, ToolRepository toolRepository) {
        this.toolService = toolService;
        this.toolRepository = toolRepository;
    }

    @QueryMapping
    public List<Tool> tools() {
        return toolService.getTools();
    }

    @MutationMapping
    public Tool createTool(@Argument ToolService.ToolInput input) {
        return toolService.createTool(input);
    }

    @MutationMapping
    public Tool updateTool(@Argument Long id, @Argument ToolService.ToolInput input) {
        return toolService.updateTool(id, input);
    }

    @MutationMapping
    public Boolean deleteTool(@Argument Long id) {
        toolService.deleteTool(id);
        return true;
    }

    @SchemaMapping(typeName = "PlaceDrawer", field = "tools")
    public List<Tool> toolsOfDrawer(PlaceDrawer drawer) {
        var tools = toolRepository.findByDrawerId(drawer.getId());
        return tools == null ? List.of() : tools;
    }
}
