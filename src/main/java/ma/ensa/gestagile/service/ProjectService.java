package ma.ensa.gestagile.service;

import ma.ensa.gestagile.dto.request.ProjectMemberRequestDTO;
import ma.ensa.gestagile.dto.request.ProjectRequestDTO;
import ma.ensa.gestagile.dto.response.ProjectMemberResponseDTO;
import ma.ensa.gestagile.dto.response.ProjectResponseDTO;
import ma.ensa.gestagile.enums.Role;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    ProjectResponseDTO createProject(ProjectRequestDTO dto);

    ProjectResponseDTO updateProject(Long id, ProjectRequestDTO dto);

    boolean deleteProject(Long id);

    List<ProjectResponseDTO> findAllProjects();

    Optional<ProjectResponseDTO> findProjectById(Long id);

    List<ProjectResponseDTO> findProjectsByMemberId(Long userId);

    List<ProjectMemberResponseDTO> findProjectMembers(Long projectId);

    ProjectResponseDTO addMemberToProject(Long projectId, ProjectMemberRequestDTO dto);

    ProjectResponseDTO updateMemberRole(Long projectId, Long userId, Role newRole);

    ProjectResponseDTO removeMemberFromProject(Long projectId, Long userId);
}
