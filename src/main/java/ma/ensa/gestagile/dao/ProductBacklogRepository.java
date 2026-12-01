package ma.ensa.gestagile.dao;

import ma.ensa.gestagile.entity.ProductBacklog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductBacklogRepository extends JpaRepository<ProductBacklog, Long> {
}
