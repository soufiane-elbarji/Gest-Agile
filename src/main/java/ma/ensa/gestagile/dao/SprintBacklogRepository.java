package ma.ensa.gestagile.dao;

import ma.ensa.gestagile.entity.SprintBacklog;
import ma.ensa.gestagile.enums.SprintStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SprintBacklogRepository extends JpaRepository<SprintBacklog, Long> {
    List<SprintBacklog> findByProjectId(Long projectId);

    List<SprintBacklog> findByProjectIdAndStatus(Long projectId, SprintStatus status);

    boolean existsByProjectIdAndStatus(Long projectId, SprintStatus status);
}
