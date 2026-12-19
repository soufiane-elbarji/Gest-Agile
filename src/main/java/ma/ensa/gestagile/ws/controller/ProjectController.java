package ma.ensa.gestagile.ws.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.ensa.gestagile.dto.request.ProductBacklogRequestDTO;
import ma.ensa.gestagile.dto.request.ProjectMemberRequestDTO;
import ma.ensa.gestagile.dto.request.ProjectRequestDTO;
import ma.ensa.gestagile.dto.request.SprintBacklogRequestDTO;
import ma.ensa.gestagile.dto.response.ProductBacklogResponseDTO;
import ma.ensa.gestagile.dto.response.ProjectMemberResponseDTO;
import ma.ensa.gestagile.dto.response.ProjectResponseDTO;
import ma.ensa.gestagile.dto.response.SprintBacklogResponseDTO;
import ma.ensa.gestagile.enums.Role;
import ma.ensa.gestagile.enums.SprintStatus;
import ma.ensa.gestagile.service.ProductBacklogService;
import ma.ensa.gestagile.service.ProjectService;
import ma.ensa.gestagile.service.SprintBacklogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/projects")
@Tag(name = "Projects", description = "Gestion des projets Agile et de leurs membres")
public class ProjectController {

    private final ProjectService projectService;
    private final ProductBacklogService productBacklogService;
    private final SprintBacklogService sprintBacklogService;

    public ProjectController(
            ProjectService projectService,
            ProductBacklogService productBacklogService,
            SprintBacklogService sprintBacklogService) {
        this.projectService = projectService;
        this.productBacklogService = productBacklogService;
        this.sprintBacklogService = sprintBacklogService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects(
            @RequestParam(required = false) Long memberId) {
        List<ProjectResponseDTO> projects = memberId != null
                ? projectService.findProjectsByMemberId(memberId)
                : projectService.findAllProjects();
        return projects.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Long id) {
        return projectService.findProjectById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> createProject(@Valid @RequestBody ProjectRequestDTO dto) {
        ProjectResponseDTO created = projectService.createProject(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRequestDTO dto) {
        return ResponseEntity.ok(projectService.updateProject(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable Long id) {
        return projectService.deleteProject(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{projectId}/members")
    public ResponseEntity<List<ProjectMemberResponseDTO>> getProjectMembers(@PathVariable Long projectId) {
        List<ProjectMemberResponseDTO> members = projectService.findProjectMembers(projectId);
        return members.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(members);
    }

    @PostMapping("/{projectId}/members")
    public ResponseEntity<ProjectResponseDTO> addMemberToProject(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectMemberRequestDTO dto) {
        ProjectResponseDTO updated = projectService.addMemberToProject(projectId, dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{userId}")
                .buildAndExpand(dto.getUserId())
                .toUri();
        return ResponseEntity.created(location).body(updated);
    }

    @PutMapping("/{projectId}/members/{userId}")
    public ResponseEntity<ProjectResponseDTO> updateMemberRole(
            @PathVariable Long projectId,
            @PathVariable Long userId,
            @RequestParam Role role) {
        return ResponseEntity.ok(projectService.updateMemberRole(projectId, userId, role));
    }

    @DeleteMapping("/{projectId}/members/{userId}")
    public ResponseEntity<Void> removeMemberFromProject(
            @PathVariable Long projectId,
            @PathVariable Long userId) {
        projectService.removeMemberFromProject(projectId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/product-backlog")
    public ResponseEntity<ProductBacklogResponseDTO> getProjectProductBacklog(@PathVariable Long projectId) {
        return productBacklogService.findProductBacklogByProjectId(projectId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{projectId}/product-backlog")
    public ResponseEntity<ProductBacklogResponseDTO> createProductBacklog(
            @PathVariable Long projectId,
            @RequestBody(required = false) @Valid ProductBacklogRequestDTO dto) {
        ProductBacklogResponseDTO created = productBacklogService.createProductBacklog(projectId, dto);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/v1/product-backlogs/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{projectId}/sprints")
    public ResponseEntity<List<SprintBacklogResponseDTO>> getProjectSprints(
            @PathVariable Long projectId,
            @RequestParam(required = false) SprintStatus status) {
        List<SprintBacklogResponseDTO> sprints = status != null
                ? sprintBacklogService.findSprintBacklogsByProjectAndStatus(projectId, status)
                : sprintBacklogService.findSprintBacklogsByProject(projectId);
        return sprints.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(sprints);
    }

    @PostMapping("/{projectId}/sprints")
    public ResponseEntity<SprintBacklogResponseDTO> createSprintBacklog(
            @PathVariable Long projectId,
            @Valid @RequestBody SprintBacklogRequestDTO dto) {
        SprintBacklogResponseDTO created = sprintBacklogService.createSprintBacklog(projectId, dto);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/v1/sprint-backlogs/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
