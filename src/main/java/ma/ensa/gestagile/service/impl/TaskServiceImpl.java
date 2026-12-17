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
import ma.ensa.gestagile.enums.SprintStatus;
import ma.ensa.gestagile.enums.Status;
import ma.ensa.gestagile.mapper.TaskMapper;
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

    public TaskServiceImpl(
            TaskRepository taskRepository,
            UserStoryRepository userStoryRepository,
            SprintBacklogRepository sprintBacklogRepository,
            TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.userStoryRepository = userStoryRepository;
        this.sprintBacklogRepository = sprintBacklogRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public TaskResponseDTO createTask(Long userStoryId, TaskRequestDTO dto) {
        if (dto == null || dto.getTitle() == null || dto.getTitle().isBlank()) {
            throw new IllegalArgumentException("Task title cannot be empty");
        }

        UserStory userStory = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new EntityNotFoundException("UserStory not found with id: " + userStoryId));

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
        ensureSprintNotClosed(task.getSprintBacklog());

        taskRepository.delete(task);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> findAllTasks() {
        return taskMapper.toResponseDTOList(taskRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TaskResponseDTO> findTaskById(Long id) {
        return taskRepository.findById(id).map(taskMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> findTasksByUserStory(Long userStoryId) {
        if (!userStoryRepository.existsById(userStoryId)) {
            throw new EntityNotFoundException("UserStory not found with id: " + userStoryId);
        }
        return taskMapper.toResponseDTOList(taskRepository.findByUserStoryId(userStoryId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> findTasksBySprintBacklog(Long sprintBacklogId) {
        if (!sprintBacklogRepository.existsById(sprintBacklogId)) {
            throw new EntityNotFoundException("SprintBacklog not found with id: " + sprintBacklogId);
        }
        return taskMapper.toResponseDTOList(taskRepository.findBySprintBacklogId(sprintBacklogId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> findTasksBySprintBacklogAndStatus(Long sprintBacklogId, Status status) {
        if (!sprintBacklogRepository.existsById(sprintBacklogId)) {
            throw new EntityNotFoundException("SprintBacklog not found with id: " + sprintBacklogId);
        }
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
        ensureSprintNotClosed(task.getSprintBacklog());

        task.setStatus(status);
        return taskMapper.toResponseDTO(taskRepository.save(task));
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
