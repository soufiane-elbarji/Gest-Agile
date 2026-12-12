package ma.ensa.gestagile.mapper;

import ma.ensa.gestagile.dto.request.ProductBacklogRequestDTO;
import ma.ensa.gestagile.dto.response.ProductBacklogResponseDTO;
import ma.ensa.gestagile.entity.ProductBacklog;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductBacklogMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "epics", ignore = true)
    @Mapping(target = "userStories", ignore = true)
    ProductBacklog toEntity(ProductBacklogRequestDTO dto);

    @Mapping(source = "project.id", target = "projectId")
    ProductBacklogResponseDTO toResponseDTO(ProductBacklog productBacklog);

    List<ProductBacklogResponseDTO> toResponseDTOList(List<ProductBacklog> productBacklogs);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "project", ignore = true)
    @Mapping(target = "epics", ignore = true)
    @Mapping(target = "userStories", ignore = true)
    void updateEntityFromDto(ProductBacklogRequestDTO dto, @MappingTarget ProductBacklog productBacklog);
}
