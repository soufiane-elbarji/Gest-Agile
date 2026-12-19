package ma.ensa.gestagile.ws.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.ensa.gestagile.dto.request.SprintBacklogRequestDTO;
import ma.ensa.gestagile.dto.response.SprintBacklogResponseDTO;
import ma.ensa.gestagile.dto.response.TaskResponseDTO;
import ma.ensa.gestagile.dto.response.UserStoryResponseDTO;
import ma.ensa.gestagile.enums.Status;
import ma.ensa.gestagile.service.SprintBacklogService;
import ma.ensa.gestagile.service.TaskService;
import ma.ensa.gestagile.service.UserStoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/sprint-backlogs")
@Tag(name = "Sprint Backlogs", description = "Gestion des Sprints et des Sprint Backlogs")
public class SprintBacklogController {

    private final SprintBacklogService sprintBacklogService;
    private final UserStoryService userStoryService;
    private final TaskService taskService;

    public SprintBacklogController(
            SprintBacklogService sprintBacklogService,
            UserStoryService userStoryService,
            TaskService taskService) {
        this.sprintBacklogService = sprintBacklogService;
        this.userStoryService = userStoryService;
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<List<SprintBacklogResponseDTO>> getAllSprintBacklogs() {
        List<SprintBacklogResponseDTO> sprints = sprintBacklogService.findAllSprintBacklogs();
        return sprints.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(sprints);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SprintBacklogResponseDTO> getSprintBacklogById(@PathVariable Long id) {
        return sprintBacklogService.findSprintBacklogById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<SprintBacklogResponseDTO> updateSprintBacklog(
            @PathVariable Long id,
            @Valid @RequestBody SprintBacklogRequestDTO dto) {
        return ResponseEntity.ok(sprintBacklogService.updateSprintBacklog(id, dto));
    }

    @PutMapping("/{id}/start")
    public ResponseEntity<SprintBacklogResponseDTO> startSprint(@PathVariable Long id) {
        return ResponseEntity.ok(sprintBacklogService.startSprint(id));
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<SprintBacklogResponseDTO> closeSprint(@PathVariable Long id) {
        return ResponseEntity.ok(sprintBacklogService.closeSprint(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSprintBacklog(@PathVariable Long id) {
        return sprintBacklogService.deleteSprintBacklog(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{sprintBacklogId}/user-stories")
    public ResponseEntity<List<UserStoryResponseDTO>> getUserStoriesBySprint(@PathVariable Long sprintBacklogId) {
        List<UserStoryResponseDTO> stories = userStoryService.findUserStoriesBySprintBacklog(sprintBacklogId);
        return stories.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(stories);
    }

    @GetMapping("/{sprintBacklogId}/tasks")
    public ResponseEntity<List<TaskResponseDTO>> getTasksBySprint(
            @PathVariable Long sprintBacklogId,
            @RequestParam(required = false) Status status) {
        List<TaskResponseDTO> tasks = status != null
                ? taskService.findTasksBySprintBacklogAndStatus(sprintBacklogId, status)
                : taskService.findTasksBySprintBacklog(sprintBacklogId);
        return tasks.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(tasks);
    }
}
