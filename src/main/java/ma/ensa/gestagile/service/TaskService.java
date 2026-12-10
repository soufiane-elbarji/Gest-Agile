package ma.ensa.gestagile.service;

import ma.ensa.gestagile.entity.Task;
import ma.ensa.gestagile.enums.Status;

import java.util.List;
import java.util.Optional;

public interface TaskService {

    Task createTask(Long userStoryId, Task task);

    Task updateTask(Long id, Task task);

    boolean deleteTask(Long id);

    List<Task> findAllTasks();

    Optional<Task> findTaskById(Long id);

    List<Task> findTasksByUserStory(Long userStoryId);

    List<Task> findTasksBySprintBacklog(Long sprintBacklogId);

    List<Task> findTasksBySprintBacklogAndStatus(Long sprintBacklogId, Status status);

    Task updateTaskStatus(Long id, Status status);
}
