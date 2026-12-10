package ma.ensa.gestagile.dao;

import ma.ensa.gestagile.entity.Task;
import ma.ensa.gestagile.enums.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserStoryId(Long userStoryId);

    List<Task> findBySprintBacklogId(Long sprintBacklogId);

    List<Task> findBySprintBacklogIdAndStatus(Long sprintBacklogId, Status status);
}
