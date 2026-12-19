package ma.ensa.gestagile.mapper;

import ma.ensa.gestagile.dto.request.UserCreateDTO;
import ma.ensa.gestagile.dto.request.UserUpdateDTO;
import ma.ensa.gestagile.dto.response.UserResponseDTO;
import ma.ensa.gestagile.entity.User;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "memberships", ignore = true)
    User toEntity(UserCreateDTO dto);

    UserResponseDTO toResponseDTO(User user);

    List<UserResponseDTO> toResponseDTOList(List<User> users);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "memberships", ignore = true)
    void updateEntityFromDto(UserUpdateDTO dto, @MappingTarget User user);
}
