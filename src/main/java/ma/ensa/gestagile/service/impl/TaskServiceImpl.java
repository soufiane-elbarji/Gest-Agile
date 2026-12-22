package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.SprintBacklogRepository;
import ma.ensa.gestagile.dao.TaskRepository;
import ma.ensa.gestagile.dao.UserStoryRepository;
import ma.ensa.gestagile.dto.request.TaskRequestDTO;
import ma.ensa.gestagile.dto.response.TaskResponseDTO;
import ma.ensa.gestagile.entity.SprintBacklog;
import ma.ensa.gestagile.entity.Task;
import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.enums.Role;
import ma.ensa.gestagile.enums.SprintStatus;
import ma.ensa.gestagile.enums.Status;
import ma.ensa.gestagile.mapper.TaskMapper;
import ma.ensa.gestagile.security.ProjectAuthorizationService;
import ma.ensa.gestagile.service.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserStoryRepository userStoryRepository;
    private final SprintBacklogRepository sprintBacklogRepository;
    private final TaskMapper taskMapper;
    private final ProjectAuthorizationService authorizationService;

    public TaskServiceImpl(
            TaskRepository taskRepository,
            UserStoryRepository userStoryRepository,
            SprintBacklogRepository sprintBacklogRepository,
            TaskMapper taskMapper,
            ProjectAuthorizationService authorizationService) {
        this.taskRepository = taskRepository;
        this.userStoryRepository = userStoryRepository;
        this.sprintBacklogRepository = sprintBacklogRepository;
        this.taskMapper = taskMapper;
        this.authorizationService = authorizationService;
    }

    @Override
    public TaskResponseDTO createTask(Long userStoryId, TaskRequestDTO dto) {
        if (dto == null || dto.getTitle() == null || dto.getTitle().isBlank()) {
            throw new IllegalArgumentException("Task title cannot be empty");
        }

        UserStory userStory = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new EntityNotFoundException("UserStory not found with id: " + userStoryId));
        authorizationService.checkRole(getProjectId(userStory), Role.DEVELOPER, Role.SCRUM_MASTER);

        ensureSprintNotClosed(userStory.getSprintBacklog());

        Task task = taskMapper.toEntity(dto);
        task.setUserStory(userStory);
        task.setSprintBacklog(userStory.getSprintBacklog());

        if (task.getStatus() == null) {
            task.setStatus(Status.TO_DO);
        }

        Task saved = taskRepository.save(task);
        return taskMapper.toResponseDTO(saved);
    }

    @Override
    public TaskResponseDTO updateTask(Long id, TaskRequestDTO dto) {
        Task existing = getTaskOrThrow(id);
        authorizationService.checkRole(getProjectId(existing.getUserStory()), Role.DEVELOPER, Role.SCRUM_MASTER);
        ensureSprintNotClosed(existing.getSprintBacklog());

        if (dto.getTitle() != null && dto.getTitle().isBlank()) {
            throw new IllegalArgumentException("Task title cannot be blank");
        }

        taskMapper.updateEntityFromDto(dto, existing);
        Task saved = taskRepository.save(existing);
        return taskMapper.toResponseDTO(saved);
    }

    @Override
    public boolean deleteTask(Long id) {
        Optional<Task> taskOpt = taskRepository.findById(id);
        if (taskOpt.isEmpty()) {
            return false;
        }

        Task task = taskOpt.get();
        authorizationService.checkRole(getProjectId(task.getUserStory()), Role.DEVELOPER, Role.SCRUM_MASTER);
        ensureSprintNotClosed(task.getSprintBacklog());

        taskRepository.delete(task);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> findAllTasks() {
        Long currentUserId = authorizationService.getCurrentUserId();
        List<Task> accessible = taskRepository.findAll().stream()
                .filter(t -> t.getUserStory() != null
                        && t.getUserStory().getProductBacklog() != null
                        && t.getUserStory().getProductBacklog().getProject() != null
                        && authorizationService.isMember(currentUserId, getProjectId(t.getUserStory())))
                .toList();
        return taskMapper.toResponseDTOList(accessible);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TaskResponseDTO> findTaskById(Long id) {
        Optional<Task> task = taskRepository.findById(id);
        task.ifPresent(t -> authorizationService.checkMember(getProjectId(t.getUserStory())));
        return task.map(taskMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> findTasksByUserStory(Long userStoryId) {
        UserStory userStory = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new EntityNotFoundException("UserStory not found with id: " + userStoryId));
        authorizationService.checkMember(getProjectId(userStory));
        return taskMapper.toResponseDTOList(taskRepository.findByUserStoryId(userStoryId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> findTasksBySprintBacklog(Long sprintBacklogId) {
        SprintBacklog sprint = sprintBacklogRepository.findById(sprintBacklogId)
                .orElseThrow(() -> new EntityNotFoundException("SprintBacklog not found with id: " + sprintBacklogId));
        authorizationService.checkMember(sprint.getProject().getId());
        return taskMapper.toResponseDTOList(taskRepository.findBySprintBacklogId(sprintBacklogId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> findTasksBySprintBacklogAndStatus(Long sprintBacklogId, Status status) {
        SprintBacklog sprint = sprintBacklogRepository.findById(sprintBacklogId)
                .orElseThrow(() -> new EntityNotFoundException("SprintBacklog not found with id: " + sprintBacklogId));
        authorizationService.checkMember(sprint.getProject().getId());
        if (status == null) {
            throw new IllegalArgumentException("Status filter cannot be null");
        }
        return taskMapper.toResponseDTOList(
                taskRepository.findBySprintBacklogIdAndStatus(sprintBacklogId, status));
    }

    @Override
    public TaskResponseDTO updateTaskStatus(Long id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        Task task = getTaskOrThrow(id);
        authorizationService.checkRole(getProjectId(task.getUserStory()), Role.DEVELOPER, Role.SCRUM_MASTER);
        ensureSprintNotClosed(task.getSprintBacklog());

        task.setStatus(status);
        return taskMapper.toResponseDTO(taskRepository.save(task));
    }

    private Long getProjectId(UserStory userStory) {
        return userStory.getProductBacklog().getProject().getId();
    }

    private Task getTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task not found with id: " + id));
    }

    private void ensureSprintNotClosed(SprintBacklog sprint) {
        if (sprint != null && sprint.getStatus() == SprintStatus.CLOSED) {
            throw new IllegalStateException("Cannot modify tasks belonging to a closed Sprint");
        }
    }
}
