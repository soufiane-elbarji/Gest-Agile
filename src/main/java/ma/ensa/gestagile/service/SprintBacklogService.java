package ma.ensa.gestagile.service;

import ma.ensa.gestagile.entity.SprintBacklog;
import ma.ensa.gestagile.enums.SprintStatus;

import java.util.List;
import java.util.Optional;

public interface SprintBacklogService {

    SprintBacklog createSprintBacklog(Long projectId, SprintBacklog sprintBacklog);

    SprintBacklog updateSprintBacklog(Long id, SprintBacklog sprintBacklog);

    boolean deleteSprintBacklog(Long id);

    List<SprintBacklog> findAllSprintBacklogs();

    Optional<SprintBacklog> findSprintBacklogById(Long id);

    List<SprintBacklog> findSprintBacklogsByProject(Long projectId);

    List<SprintBacklog> findSprintBacklogsByProjectAndStatus(Long projectId, SprintStatus status);

    SprintBacklog startSprint(Long id);

    SprintBacklog closeSprint(Long id);
}
