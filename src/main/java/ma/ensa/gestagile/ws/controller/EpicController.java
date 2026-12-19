package ma.ensa.gestagile.ws.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import ma.ensa.gestagile.dto.request.EpicRequestDTO;
import ma.ensa.gestagile.dto.response.EpicResponseDTO;
import ma.ensa.gestagile.dto.response.UserStoryResponseDTO;
import ma.ensa.gestagile.service.EpicService;
import ma.ensa.gestagile.service.UserStoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/epics")
@Tag(name = "Epics", description = "Gestion des Epics")
public class EpicController {

    private final EpicService epicService;
    private final UserStoryService userStoryService;

    public EpicController(EpicService epicService, UserStoryService userStoryService) {
        this.epicService = epicService;
        this.userStoryService = userStoryService;
    }

    @GetMapping
    public ResponseEntity<List<EpicResponseDTO>> getAllEpics() {
        List<EpicResponseDTO> epics = epicService.findAllEpics();
        return epics.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(epics);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EpicResponseDTO> getEpicById(@PathVariable Long id) {
        return epicService.findEpicById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<EpicResponseDTO> updateEpic(
            @PathVariable Long id,
            @Valid @RequestBody EpicRequestDTO dto) {
        return ResponseEntity.ok(epicService.updateEpic(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEpic(@PathVariable Long id) {
        return epicService.deleteEpic(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/{epicId}/user-stories")
    public ResponseEntity<List<UserStoryResponseDTO>> getUserStoriesByEpic(@PathVariable Long epicId) {
        List<UserStoryResponseDTO> stories = userStoryService.findUserStoriesByEpic(epicId);
        return stories.isEmpty()
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(stories);
    }
}
