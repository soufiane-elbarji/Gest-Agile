package ma.ensa.gestagile.service;

import ma.ensa.gestagile.dto.request.SprintBacklogRequestDTO;
import ma.ensa.gestagile.dto.response.SprintBacklogResponseDTO;
import ma.ensa.gestagile.enums.SprintStatus;

import java.util.List;
import java.util.Optional;

public interface SprintBacklogService {

    SprintBacklogResponseDTO createSprintBacklog(Long projectId, SprintBacklogRequestDTO dto);

    SprintBacklogResponseDTO updateSprintBacklog(Long id, SprintBacklogRequestDTO dto);

    boolean deleteSprintBacklog(Long id);

    List<SprintBacklogResponseDTO> findAllSprintBacklogs();

    Optional<SprintBacklogResponseDTO> findSprintBacklogById(Long id);

    List<SprintBacklogResponseDTO> findSprintBacklogsByProject(Long projectId);

    List<SprintBacklogResponseDTO> findSprintBacklogsByProjectAndStatus(Long projectId, SprintStatus status);

    SprintBacklogResponseDTO startSprint(Long id);

    SprintBacklogResponseDTO closeSprint(Long id);
}
