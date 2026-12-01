package ma.ensa.gestagile.dao;

import ma.ensa.gestagile.entity.Epic;
import ma.ensa.gestagile.entity.UserStory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EpicRepository extends JpaRepository<Epic, Long> {
}
