package ma.ensa.gestagile.mapper;

import ma.ensa.gestagile.dto.request.TaskRequestDTO;
import ma.ensa.gestagile.dto.response.TaskResponseDTO;
import ma.ensa.gestagile.entity.Task;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userStory", ignore = true)
    @Mapping(target = "sprintBacklog", ignore = true)
    Task toEntity(TaskRequestDTO dto);

    @Mapping(source = "userStory.id", target = "userStoryId")
    @Mapping(source = "sprintBacklog.id", target = "sprintBacklogId")
    TaskResponseDTO toResponseDTO(Task task);

    List<TaskResponseDTO> toResponseDTOList(List<Task> tasks);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userStory", ignore = true)
    @Mapping(target = "sprintBacklog", ignore = true)
    void updateEntityFromDto(TaskRequestDTO dto, @MappingTarget Task task);
}
