package ma.ensa.gestagile.mapper;

import ma.ensa.gestagile.dto.response.ProjectMemberResponseDTO;
import ma.ensa.gestagile.entity.ProjectMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectMemberMapper {

    @Mapping(source = "project.id", target = "projectId")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "user.email", target = "email")
    ProjectMemberResponseDTO toResponseDTO(ProjectMember projectMember);

    List<ProjectMemberResponseDTO> toResponseDTOList(List<ProjectMember> projectMembers);
}
