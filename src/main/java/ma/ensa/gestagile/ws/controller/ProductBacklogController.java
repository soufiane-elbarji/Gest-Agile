package ma.ensa.gestagile.ws.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.ensa.gestagile.dto.request.EpicRequestDTO;
import ma.ensa.gestagile.dto.request.ProductBacklogRequestDTO;
import ma.ensa.gestagile.dto.request.UserStoryRequestDTO;
import ma.ensa.gestagile.dto.response.EpicResponseDTO;
import ma.ensa.gestagile.dto.response.ProductBacklogResponseDTO;
import ma.ensa.gestagile.dto.response.UserStoryResponseDTO;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.Status;
import ma.ensa.gestagile.service.EpicService;
import ma.ensa.gestagile.service.ProductBacklogService;
import ma.ensa.gestagile.service.UserStoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v1/product-backlogs")
@Tag(name = "Product Backlogs", description = "Gestion des Product Backlogs, filtrage et priorisation")
public class ProductBacklogController {

    private final ProductBacklogService productBacklogService;
    private final EpicService epicService;
    private final UserStoryService userStoryService;

    public ProductBacklogController(
            ProductBacklogService productBacklogService,
            EpicService epicService,
            UserStoryService userStoryService) {
        this.productBacklogService = productBacklogService;
        this.epicService = epicService;
        this.userStoryService = userStoryService;
    }

    @GetMapping
    public ResponseEntity<List<ProductBacklogResponseDTO>> getAllProductBacklogs() {
        List<ProductBacklogResponseDTO> backlogs = productBacklogService.findAllProductBacklogs();
        return backlogs.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(backlogs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductBacklogResponseDTO> getProductBacklogById(@PathVariable Long id) {
        return productBacklogService.findProductBacklogById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductBacklogResponseDTO> updateProductBacklog(
            @PathVariable Long id,
            @Valid @RequestBody ProductBacklogRequestDTO dto) {
        return ResponseEntity.ok(productBacklogService.updateProductBacklog(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProductBacklog(@PathVariable Long id) {
        return productBacklogService.deleteProductBacklog(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{backlogId}/epics")
    public ResponseEntity<List<EpicResponseDTO>> getEpicsByBacklog(@PathVariable Long backlogId) {
        List<EpicResponseDTO> epics = epicService.findEpicsByProductBacklog(backlogId);
        return epics.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(epics);
    }

    @PostMapping("/{backlogId}/epics")
    public ResponseEntity<EpicResponseDTO> createEpicInBacklog(
            @PathVariable Long backlogId,
            @Valid @RequestBody EpicRequestDTO dto) {
        EpicResponseDTO created = epicService.createEpic(backlogId, dto);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/v1/epics/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{backlogId}/user-stories")
    public ResponseEntity<List<UserStoryResponseDTO>> getUserStoriesByBacklog(
            @PathVariable Long backlogId,
            @RequestParam(required = false) Priority priority,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false, defaultValue = "false") boolean unassigned,
            @RequestParam(required = false) String sort) {
        List<UserStoryResponseDTO> stories;
        if (priority != null) {
            stories = productBacklogService.filterStoriesByPriority(backlogId, priority);
        } else if (status != null) {
            stories = productBacklogService.filterStoriesByStatus(backlogId, status);
        } else if (unassigned) {
            stories = productBacklogService.getUnassignedStories(backlogId);
        } else if ("priority".equalsIgnoreCase(sort)) {
            stories = productBacklogService.getPrioritizedStories(backlogId);
        } else {
            stories = userStoryService.findUserStoriesByProductBacklog(backlogId);
        }

        return stories.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(stories);
    }

    @PostMapping("/{backlogId}/user-stories")
    public ResponseEntity<UserStoryResponseDTO> createUserStoryInBacklog(
            @PathVariable Long backlogId,
            @Valid @RequestBody UserStoryRequestDTO dto) {
        UserStoryResponseDTO created = userStoryService.createUserStory(backlogId, dto);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/v1/user-stories/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }
}
