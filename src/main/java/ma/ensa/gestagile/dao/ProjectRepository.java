package ma.ensa.gestagile.dao;

import ma.ensa.gestagile.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
}
