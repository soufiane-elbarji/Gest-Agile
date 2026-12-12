package ma.ensa.gestagile.mapper;

import ma.ensa.gestagile.dto.request.EpicRequestDTO;
import ma.ensa.gestagile.dto.response.EpicResponseDTO;
import ma.ensa.gestagile.entity.Epic;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EpicMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "defaultEpic", ignore = true)
    @Mapping(target = "productBacklog", ignore = true)
    @Mapping(target = "userStories", ignore = true)
    Epic toEntity(EpicRequestDTO dto);

    @Mapping(source = "productBacklog.id", target = "productBacklogId")
    EpicResponseDTO toResponseDTO(Epic epic);

    List<EpicResponseDTO> toResponseDTOList(List<Epic> epics);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "defaultEpic", ignore = true)
    @Mapping(target = "productBacklog", ignore = true)
    @Mapping(target = "userStories", ignore = true)
    void updateEntityFromDto(EpicRequestDTO dto, @MappingTarget Epic epic);
}
