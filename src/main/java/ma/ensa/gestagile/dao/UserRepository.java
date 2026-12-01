package ma.ensa.gestagile.dao;

import ma.ensa.gestagile.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {
}
