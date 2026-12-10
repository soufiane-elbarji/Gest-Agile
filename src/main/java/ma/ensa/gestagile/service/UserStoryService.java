package ma.ensa.gestagile.service;

import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.Status;

import java.util.List;
import java.util.Optional;

public interface UserStoryService {

    UserStory createUserStory(Long productBacklogId, UserStory userStory);

    UserStory updateUserStory(Long id, UserStory userStory);

    boolean deleteUserStory(Long id);

    List<UserStory> findAllUserStories();

    Optional<UserStory> findUserStoryById(Long id);

    List<UserStory> findUserStoriesByProductBacklog(Long productBacklogId);

    List<UserStory> findUserStoriesByEpic(Long epicId);

    List<UserStory> findUserStoriesBySprintBacklog(Long sprintBacklogId);

    UserStory updateStatus(Long id, Status status);

    UserStory updatePriority(Long id, Priority priority);

    UserStory assignToEpic(Long userStoryId, Long epicId);

    UserStory assignToSprint(Long userStoryId, Long sprintBacklogId);

    UserStory removeFromSprint(Long userStoryId);
}
