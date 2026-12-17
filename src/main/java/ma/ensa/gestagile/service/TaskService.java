package ma.ensa.gestagile.service;

import ma.ensa.gestagile.dto.request.TaskRequestDTO;
import ma.ensa.gestagile.dto.response.TaskResponseDTO;
import ma.ensa.gestagile.enums.Status;

import java.util.List;
import java.util.Optional;

public interface TaskService {

    TaskResponseDTO createTask(Long userStoryId, TaskRequestDTO dto);

    TaskResponseDTO updateTask(Long id, TaskRequestDTO dto);

    boolean deleteTask(Long id);

    List<TaskResponseDTO> findAllTasks();

    Optional<TaskResponseDTO> findTaskById(Long id);

    List<TaskResponseDTO> findTasksByUserStory(Long userStoryId);

    List<TaskResponseDTO> findTasksBySprintBacklog(Long sprintBacklogId);

    List<TaskResponseDTO> findTasksBySprintBacklogAndStatus(Long sprintBacklogId, Status status);

    TaskResponseDTO updateTaskStatus(Long id, Status status);
}
