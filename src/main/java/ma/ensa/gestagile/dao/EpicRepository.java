package ma.ensa.gestagile.dao;

import ma.ensa.gestagile.entity.Epic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EpicRepository extends JpaRepository<Epic, Long> {
    Optional<Epic> findByProductBacklogIdAndDefaultEpicTrue(Long productBacklogId);

    List<Epic> findByProductBacklogId(Long productBacklogId);
}
