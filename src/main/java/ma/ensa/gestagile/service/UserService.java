package ma.ensa.gestagile.service;

import ma.ensa.gestagile.dto.request.UserCreateDTO;
import ma.ensa.gestagile.dto.request.UserUpdateDTO;
import ma.ensa.gestagile.dto.response.UserResponseDTO;

import java.util.List;
import java.util.Optional;

public interface UserService {

    UserResponseDTO createUser(UserCreateDTO dto);

    UserResponseDTO updateUser(Long id, UserUpdateDTO dto);

    boolean deleteUser(Long id);

    List<UserResponseDTO> findAllUsers();

    Optional<UserResponseDTO> findUserById(Long id);
}
