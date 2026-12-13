package live.switchly.api.controller;

import live.switchly.api.dto.CreateFlagRequest;
import live.switchly.api.dto.FlagResponse;
import live.switchly.api.dto.UpdateFlagStateRequest;
import live.switchly.api.service.AccessService;
import live.switchly.api.service.FlagService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class FlagController {

    private final FlagService flagService;
    private final AccessService accessService;

    public FlagController(FlagService flagService, AccessService accessService) {
        this.flagService = flagService;
        this.accessService = accessService;
    }

    @PostMapping("/projects/{projectId}/flags")
    @ResponseStatus(HttpStatus.CREATED)
    public FlagResponse create(@PathVariable UUID projectId, @Valid @RequestBody CreateFlagRequest request) {
        accessService.checkProject(projectId);
        return flagService.create(projectId, request.key(), request.name());
    }

    @GetMapping("/projects/{projectId}/flags")
    public List<FlagResponse> getAllForProject(@PathVariable UUID projectId) {
        accessService.checkProject(projectId);
        return flagService.getAllForProject(projectId);
    }

    @GetMapping("/flags/{flagId}")
    public FlagResponse getById(@PathVariable UUID flagId) {
        accessService.checkFlag(flagId);
        return flagService.getById(flagId);
    }

    @PutMapping("/flags/{flagId}/environments/{environmentId}")
    public FlagResponse setState(@PathVariable UUID flagId,
                                 @PathVariable UUID environmentId,
                                 @Valid @RequestBody UpdateFlagStateRequest request) {
        accessService.checkFlag(flagId);
        return flagService.setEnabled(flagId, environmentId, request.enabled());
    }
}