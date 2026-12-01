package ma.ensa.gestagile.dao;

import ma.ensa.gestagile.entity.Epic;
import ma.ensa.gestagile.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task,Long> {
}
