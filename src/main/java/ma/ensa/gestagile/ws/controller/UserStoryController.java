package ma.ensa.gestagile.ws.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.ensa.gestagile.dto.request.TaskRequestDTO;
import ma.ensa.gestagile.dto.request.UserStoryRequestDTO;
import ma.ensa.gestagile.dto.response.TaskResponseDTO;
import ma.ensa.gestagile.dto.response.UserStoryResponseDTO;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.Status;
import ma.ensa.gestagile.service.TaskService;
import ma.ensa.gestagile.service.UserStoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/user-stories")
@Tag(name = "User Stories", description = "Gestion des User Stories et de leurs tâches")
public class UserStoryController {

    private final UserStoryService userStoryService;
    private final TaskService taskService;

    public UserStoryController(UserStoryService userStoryService, TaskService taskService) {
        this.userStoryService = userStoryService;
        this.taskService = taskService;
    }

    @GetMapping
    public ResponseEntity<List<UserStoryResponseDTO>> getAllUserStories() {
        List<UserStoryResponseDTO> stories = userStoryService.findAllUserStories();
        return stories.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(stories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserStoryResponseDTO> getUserStoryById(@PathVariable Long id) {
        return userStoryService.findUserStoryById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserStoryResponseDTO> updateUserStory(
            @PathVariable Long id,
            @Valid @RequestBody UserStoryRequestDTO dto) {
        return ResponseEntity.ok(userStoryService.updateUserStory(id, dto));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<UserStoryResponseDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam Status status) {
        return ResponseEntity.ok(userStoryService.updateStatus(id, status));
    }

    @PutMapping("/{id}/priority")
    public ResponseEntity<UserStoryResponseDTO> updatePriority(
            @PathVariable Long id,
            @RequestParam Priority priority) {
        return ResponseEntity.ok(userStoryService.updatePriority(id, priority));
    }

    @PutMapping("/{id}/epic/{epicId}")
    public ResponseEntity<UserStoryResponseDTO> assignToEpic(
            @PathVariable Long id,
            @PathVariable Long epicId) {
        return ResponseEntity.ok(userStoryService.assignToEpic(id, epicId));
    }

    @PutMapping("/{id}/sprint-backlog/{sprintBacklogId}")
    public ResponseEntity<UserStoryResponseDTO> assignToSprint(
            @PathVariable Long id,
            @PathVariable Long sprintBacklogId) {
        return ResponseEntity.ok(userStoryService.assignToSprint(id, sprintBacklogId));
    }

    @DeleteMapping("/{id}/sprint-backlog")
    public ResponseEntity<UserStoryResponseDTO> removeFromSprint(@PathVariable Long id) {
        return ResponseEntity.ok(userStoryService.removeFromSprint(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUserStory(@PathVariable Long id) {
        return userStoryService.deleteUserStory(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{userStoryId}/tasks")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByUserStory(@PathVariable Long userStoryId) {
        List<TaskResponseDTO> tasks = taskService.findTasksByUserStory(userStoryId);
        return tasks.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(tasks);
    }

    @PostMapping("/{userStoryId}/tasks")
    public ResponseEntity<TaskResponseDTO> createTaskInUserStory(
            @PathVariable Long userStoryId,
            @Valid @RequestBody TaskRequestDTO dto) {
        TaskResponseDTO created = taskService.createTask(userStoryId, dto);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/v1/tasks/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
