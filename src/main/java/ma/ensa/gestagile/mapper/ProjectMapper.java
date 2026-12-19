package ma.ensa.gestagile.mapper;

import ma.ensa.gestagile.dto.request.ProjectRequestDTO;
import ma.ensa.gestagile.dto.response.ProjectResponseDTO;
import ma.ensa.gestagile.entity.Project;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", uses = {ProjectMemberMapper.class})
public interface ProjectMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sprintBacklogs", ignore = true)
    @Mapping(target = "productBacklog", ignore = true)
    @Mapping(target = "members", ignore = true)
    Project toEntity(ProjectRequestDTO dto);

    @Mapping(source = "productBacklog.id", target = "productBacklogId")
    ProjectResponseDTO toResponseDTO(Project project);

    List<ProjectResponseDTO> toResponseDTOList(List<Project> projects);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "sprintBacklogs", ignore = true)
    @Mapping(target = "productBacklog", ignore = true)
    @Mapping(target = "members", ignore = true)
    void updateEntityFromDto(ProjectRequestDTO dto, @MappingTarget Project project);
}
