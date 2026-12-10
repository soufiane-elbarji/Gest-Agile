package ma.ensa.gestagile.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.Status;

@Repository
public interface UserStoryRepository extends JpaRepository<UserStory, Long> {
    List<UserStory> findByEpicId(Long epicId);

    List<UserStory> findByProductBacklogId(Long productBacklogId);

    List<UserStory> findBySprintBacklogId(Long sprintBacklogId);

    List<UserStory> findByProductBacklogIdAndSprintBacklogIsNull(Long productBacklogId);

    List<UserStory> findByProductBacklogIdAndPriority(Long productBacklogId, Priority priority);

    List<UserStory> findByProductBacklogIdAndStatus(Long productBacklogId, Status status);
}
