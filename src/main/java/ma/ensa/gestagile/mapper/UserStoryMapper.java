package ma.ensa.gestagile.mapper;

import ma.ensa.gestagile.dto.request.UserStoryRequestDTO;
import ma.ensa.gestagile.dto.response.UserStoryResponseDTO;
import ma.ensa.gestagile.entity.UserStory;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserStoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "epic", ignore = true)
    @Mapping(target = "productBacklog", ignore = true)
    @Mapping(target = "sprintBacklog", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    UserStory toEntity(UserStoryRequestDTO dto);

    @Mapping(source = "epic.id", target = "epicId")
    @Mapping(source = "epic.title", target = "epicTitle")
    @Mapping(source = "productBacklog.id", target = "productBacklogId")
    @Mapping(source = "sprintBacklog.id", target = "sprintBacklogId")
    UserStoryResponseDTO toResponseDTO(UserStory userStory);

    List<UserStoryResponseDTO> toResponseDTOList(List<UserStory> userStories);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "epic", ignore = true)
    @Mapping(target = "productBacklog", ignore = true)
    @Mapping(target = "sprintBacklog", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    void updateEntityFromDto(UserStoryRequestDTO dto, @MappingTarget UserStory userStory);
}
