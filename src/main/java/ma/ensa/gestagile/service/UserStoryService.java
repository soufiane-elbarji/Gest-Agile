package ma.ensa.gestagile.service;

import ma.ensa.gestagile.dto.request.UserStoryRequestDTO;
import ma.ensa.gestagile.dto.response.UserStoryResponseDTO;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.Status;

import java.util.List;
import java.util.Optional;

public interface UserStoryService {

    UserStoryResponseDTO createUserStory(Long productBacklogId, UserStoryRequestDTO dto);

    UserStoryResponseDTO updateUserStory(Long id, UserStoryRequestDTO dto);

    boolean deleteUserStory(Long id);

    List<UserStoryResponseDTO> findAllUserStories();

    Optional<UserStoryResponseDTO> findUserStoryById(Long id);

    List<UserStoryResponseDTO> findUserStoriesByProductBacklog(Long productBacklogId);

    List<UserStoryResponseDTO> findUserStoriesByEpic(Long epicId);

    List<UserStoryResponseDTO> findUserStoriesBySprintBacklog(Long sprintBacklogId);

    UserStoryResponseDTO updateStatus(Long id, Status status);

    UserStoryResponseDTO updatePriority(Long id, Priority priority);

    UserStoryResponseDTO assignToEpic(Long userStoryId, Long epicId);

    UserStoryResponseDTO assignToSprint(Long userStoryId, Long sprintBacklogId);

    UserStoryResponseDTO removeFromSprint(Long userStoryId);
}
