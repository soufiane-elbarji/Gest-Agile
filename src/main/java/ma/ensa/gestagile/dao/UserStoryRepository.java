package ma.ensa.gestagile.dao;

import ma.ensa.gestagile.entity.UserStory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserStoryRepository extends JpaRepository<UserStory, Long> {
    List<UserStory> findByEpicId(Long epicId);

    List<UserStory> findByProductBacklogId(Long productBacklogId);
}
