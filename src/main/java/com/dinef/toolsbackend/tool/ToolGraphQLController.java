package com.dinef.toolsbackend.tool;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.stereotype.Controller;

@Controller
public class ToolGraphQLController {

    private final ToolService toolService;

    public ToolGraphQLController(ToolService toolService) {
        this.toolService = toolService;
    }

    @MutationMapping
    public Tool createTool(@Argument ToolService.CreateToolInput input) {
        return toolService.createTool(input);
    }

    @MutationMapping
    public Tool updateTool(@Argument Long id, @Argument ToolService.UpdateToolInput input) {
        return toolService.updateTool(id, input);
    }

    @MutationMapping
    public Boolean deleteTool(@Argument Long id) {
        toolService.deleteTool(id);
        return true;
    }
}
