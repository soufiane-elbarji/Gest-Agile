package ma.ensa.gestagile.dao;

import ma.ensa.gestagile.entity.SprintBacklog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SprintBacklogRepository extends JpaRepository<SprintBacklog, Long> {
}
