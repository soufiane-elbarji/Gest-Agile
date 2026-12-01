package ma.ensa.gestagile.dao;

import ma.ensa.gestagile.entity.UserStory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserStoryRepository extends JpaRepository<UserStory, Long> {
}
