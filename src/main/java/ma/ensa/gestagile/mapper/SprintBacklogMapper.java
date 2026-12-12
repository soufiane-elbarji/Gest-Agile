package ma.ensa.gestagile.mapper;

import ma.ensa.gestagile.dto.request.SprintBacklogRequestDTO;
import ma.ensa.gestagile.dto.response.SprintBacklogResponseDTO;
import ma.ensa.gestagile.entity.SprintBacklog;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SprintBacklogMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "userStories", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    SprintBacklog toEntity(SprintBacklogRequestDTO dto);

    @Mapping(source = "project.id", target = "projectId")
    SprintBacklogResponseDTO toResponseDTO(SprintBacklog sprintBacklog);

    List<SprintBacklogResponseDTO> toResponseDTOList(List<SprintBacklog> sprintBacklogs);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "userStories", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    void updateEntityFromDto(SprintBacklogRequestDTO dto, @MappingTarget SprintBacklog sprintBacklog);
}
