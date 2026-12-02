package ma.ensa.gestagile.service;

import ma.ensa.gestagile.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User createUser(User user);
    User updateUser(Long id, User user);
    boolean deleteUser(Long id);
    List<User> findAllUsers();
    Optional<User> findUserById(Long id);

}
