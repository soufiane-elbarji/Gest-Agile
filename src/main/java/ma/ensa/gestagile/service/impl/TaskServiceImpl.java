package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.SprintBacklogRepository;
import ma.ensa.gestagile.dao.TaskRepository;
import ma.ensa.gestagile.dao.UserStoryRepository;
import ma.ensa.gestagile.entity.SprintBacklog;
import ma.ensa.gestagile.entity.Task;
import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.enums.SprintStatus;
import ma.ensa.gestagile.enums.Status;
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

    public TaskServiceImpl(
            TaskRepository taskRepository,
            UserStoryRepository userStoryRepository,
            SprintBacklogRepository sprintBacklogRepository) {
        this.taskRepository = taskRepository;
        this.userStoryRepository = userStoryRepository;
        this.sprintBacklogRepository = sprintBacklogRepository;
    }

    @Override
    public Task createTask(Long userStoryId, Task task) {
        if (task == null || task.getTitle() == null || task.getTitle().isBlank()) {
            throw new IllegalArgumentException("Task title cannot be empty");
        }

        UserStory userStory = userStoryRepository.findById(userStoryId)
                .orElseThrow(() -> new EntityNotFoundException("UserStory not found with id: " + userStoryId));

        ensureSprintNotClosed(userStory.getSprintBacklog());

        task.setUserStory(userStory);
        task.setSprintBacklog(userStory.getSprintBacklog());

        if (task.getStatus() == null) {
            task.setStatus(Status.TO_DO);
        }

        return taskRepository.save(task);
    }

    @Override
    public Task updateTask(Long id, Task task) {
        Task existing = getTaskOrThrow(id);
        ensureSprintNotClosed(existing.getSprintBacklog());

        if (task.getTitle() != null && !task.getTitle().isBlank()) {
            existing.setTitle(task.getTitle());
        }
        existing.setDescription(task.getDescription());

        if (task.getStatus() != null) {
            existing.setStatus(task.getStatus());
        }

        return taskRepository.save(existing);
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
    public List<Task> findAllTasks() {
        return taskRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Task> findTaskById(Long id) {
        return taskRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> findTasksByUserStory(Long userStoryId) {
        if (!userStoryRepository.existsById(userStoryId)) {
            throw new EntityNotFoundException("UserStory not found with id: " + userStoryId);
        }
        return taskRepository.findByUserStoryId(userStoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> findTasksBySprintBacklog(Long sprintBacklogId) {
        if (!sprintBacklogRepository.existsById(sprintBacklogId)) {
            throw new EntityNotFoundException("SprintBacklog not found with id: " + sprintBacklogId);
        }
        return taskRepository.findBySprintBacklogId(sprintBacklogId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> findTasksBySprintBacklogAndStatus(Long sprintBacklogId, Status status) {
        if (!sprintBacklogRepository.existsById(sprintBacklogId)) {
            throw new EntityNotFoundException("SprintBacklog not found with id: " + sprintBacklogId);
        }
        if (status == null) {
            throw new IllegalArgumentException("Status filter cannot be null");
        }
        return taskRepository.findBySprintBacklogIdAndStatus(sprintBacklogId, status);
    }

    @Override
    public Task updateTaskStatus(Long id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        Task task = getTaskOrThrow(id);
        ensureSprintNotClosed(task.getSprintBacklog());

        task.setStatus(status);
        return taskRepository.save(task);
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
