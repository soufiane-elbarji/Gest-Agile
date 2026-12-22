package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.ProjectRepository;
import ma.ensa.gestagile.dao.SprintBacklogRepository;
import ma.ensa.gestagile.dao.TaskRepository;
import ma.ensa.gestagile.dao.UserStoryRepository;
import ma.ensa.gestagile.dto.request.SprintBacklogRequestDTO;
import ma.ensa.gestagile.dto.response.SprintBacklogResponseDTO;
import ma.ensa.gestagile.entity.Project;
import ma.ensa.gestagile.entity.SprintBacklog;
import ma.ensa.gestagile.entity.Task;
import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.enums.Role;
import ma.ensa.gestagile.enums.SprintStatus;
import ma.ensa.gestagile.enums.Status;
import ma.ensa.gestagile.mapper.SprintBacklogMapper;
import ma.ensa.gestagile.security.ProjectAuthorizationService;
import ma.ensa.gestagile.service.SprintBacklogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SprintBacklogServiceImpl implements SprintBacklogService {

    private final SprintBacklogRepository sprintBacklogRepository;
    private final ProjectRepository projectRepository;
    private final UserStoryRepository userStoryRepository;
    private final TaskRepository taskRepository;
    private final SprintBacklogMapper sprintBacklogMapper;
    private final ProjectAuthorizationService authorizationService;

    public SprintBacklogServiceImpl(
            SprintBacklogRepository sprintBacklogRepository,
            ProjectRepository projectRepository,
            UserStoryRepository userStoryRepository,
            TaskRepository taskRepository,
            SprintBacklogMapper sprintBacklogMapper,
            ProjectAuthorizationService authorizationService) {
        this.sprintBacklogRepository = sprintBacklogRepository;
        this.projectRepository = projectRepository;
        this.userStoryRepository = userStoryRepository;
        this.taskRepository = taskRepository;
        this.sprintBacklogMapper = sprintBacklogMapper;
        this.authorizationService = authorizationService;
    }

    @Override
    public SprintBacklogResponseDTO createSprintBacklog(Long projectId, SprintBacklogRequestDTO dto) {
        if (dto == null || dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("SprintBacklog name cannot be empty");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));
        authorizationService.checkRole(projectId, Role.SCRUM_MASTER);

        validateDates(dto.getStartDate(), dto.getEndDate());

        SprintBacklog sprintBacklog = sprintBacklogMapper.toEntity(dto);
        sprintBacklog.setProject(project);
        sprintBacklog.setStatus(SprintStatus.PLANNED);

        SprintBacklog saved = sprintBacklogRepository.save(sprintBacklog);
        return sprintBacklogMapper.toResponseDTO(saved);
    }

    @Override
    public SprintBacklogResponseDTO updateSprintBacklog(Long id, SprintBacklogRequestDTO dto) {
        SprintBacklog existing = getSprintOrThrow(id);
        authorizationService.checkRole(existing.getProject().getId(), Role.SCRUM_MASTER);

        if (existing.getStatus() == SprintStatus.CLOSED) {
            throw new IllegalStateException("Cannot modify a closed Sprint");
        }
        if (dto.getName() != null && dto.getName().isBlank()) {
            throw new IllegalArgumentException("SprintBacklog name cannot be blank");
        }

        LocalDate newStart = dto.getStartDate() != null ? dto.getStartDate() : existing.getStartDate();
        LocalDate newEnd = dto.getEndDate() != null ? dto.getEndDate() : existing.getEndDate();
        validateDates(newStart, newEnd);

        sprintBacklogMapper.updateEntityFromDto(dto, existing);
        SprintBacklog saved = sprintBacklogRepository.save(existing);
        return sprintBacklogMapper.toResponseDTO(saved);
    }

    @Override
    public boolean deleteSprintBacklog(Long id) {
        Optional<SprintBacklog> sprintOpt = sprintBacklogRepository.findById(id);
        if (sprintOpt.isEmpty()) {
            return false;
        }

        SprintBacklog sprint = sprintOpt.get();
        authorizationService.checkRole(sprint.getProject().getId(), Role.SCRUM_MASTER);
        if (sprint.getStatus() == SprintStatus.ACTIVE) {
            throw new IllegalStateException("Cannot delete an active Sprint; close it first");
        }

        List<Task> tasks = taskRepository.findBySprintBacklogId(id);
        tasks.forEach(task -> task.setSprintBacklog(null));
        taskRepository.saveAll(tasks);

        List<UserStory> stories = userStoryRepository.findBySprintBacklogId(id);
        stories.forEach(story -> story.setSprintBacklog(null));
        userStoryRepository.saveAll(stories);

        sprintBacklogRepository.delete(sprint);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintBacklogResponseDTO> findAllSprintBacklogs() {
        Long currentUserId = authorizationService.getCurrentUserId();
        List<SprintBacklog> accessible = sprintBacklogRepository.findAll().stream()
                .filter(s -> s.getProject() != null
                        && authorizationService.isMember(currentUserId, s.getProject().getId()))
                .toList();
        return sprintBacklogMapper.toResponseDTOList(accessible);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SprintBacklogResponseDTO> findSprintBacklogById(Long id) {
        Optional<SprintBacklog> sprint = sprintBacklogRepository.findById(id);
        sprint.ifPresent(s -> authorizationService.checkMember(s.getProject().getId()));
        return sprint.map(sprintBacklogMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintBacklogResponseDTO> findSprintBacklogsByProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new EntityNotFoundException("Project not found with id: " + projectId);
        }
        authorizationService.checkMember(projectId);
        return sprintBacklogMapper.toResponseDTOList(sprintBacklogRepository.findByProjectId(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintBacklogResponseDTO> findSprintBacklogsByProjectAndStatus(Long projectId, SprintStatus status) {
        if (!projectRepository.existsById(projectId)) {
            throw new EntityNotFoundException("Project not found with id: " + projectId);
        }
        authorizationService.checkMember(projectId);
        if (status == null) {
            throw new IllegalArgumentException("SprintStatus filter cannot be null");
        }
        return sprintBacklogMapper.toResponseDTOList(
                sprintBacklogRepository.findByProjectIdAndStatus(projectId, status));
    }

    @Override
    public SprintBacklogResponseDTO startSprint(Long id) {
        SprintBacklog sprint = getSprintOrThrow(id);
        authorizationService.checkRole(sprint.getProject().getId(), Role.SCRUM_MASTER);

        if (sprint.getStatus() != SprintStatus.PLANNED) {
            throw new IllegalStateException("Only a PLANNED Sprint can be started (current: " + sprint.getStatus() + ")");
        }

        if (sprint.getProject() != null
                && sprintBacklogRepository.existsByProjectIdAndStatus(sprint.getProject().getId(), SprintStatus.ACTIVE)) {
            throw new IllegalStateException("Project already has an ACTIVE Sprint");
        }

        if (sprint.getStartDate() == null) {
            sprint.setStartDate(LocalDate.now());
        }
        validateDates(sprint.getStartDate(), sprint.getEndDate());

        sprint.setStatus(SprintStatus.ACTIVE);
        return sprintBacklogMapper.toResponseDTO(sprintBacklogRepository.save(sprint));
    }

    @Override
    public SprintBacklogResponseDTO closeSprint(Long id) {
        SprintBacklog sprint = getSprintOrThrow(id);
        authorizationService.checkRole(sprint.getProject().getId(), Role.SCRUM_MASTER);

        if (sprint.getStatus() != SprintStatus.ACTIVE) {
            throw new IllegalStateException("Only an ACTIVE Sprint can be closed (current: " + sprint.getStatus() + ")");
        }

        if (sprint.getEndDate() == null) {
            sprint.setEndDate(LocalDate.now());
        }

        List<UserStory> sprintStories = userStoryRepository.findBySprintBacklogId(id);
        for (UserStory story : sprintStories) {
            if (story.getStatus() != Status.DONE) {
                story.setSprintBacklog(null);
                if (story.getTasks() != null) {
                    story.getTasks().forEach(task -> task.setSprintBacklog(null));
                }
            }
        }
        userStoryRepository.saveAll(sprintStories);

        sprint.setStatus(SprintStatus.CLOSED);
        return sprintBacklogMapper.toResponseDTO(sprintBacklogRepository.save(sprint));
    }

    private SprintBacklog getSprintOrThrow(Long id) {
        return sprintBacklogRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("SprintBacklog not found with id: " + id));
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Sprint endDate cannot be before startDate");
        }
    }
}
