package ma.ensa.gestagile.service;

import ma.ensa.gestagile.dto.request.ProjectRequestDTO;
import ma.ensa.gestagile.dto.response.ProjectResponseDTO;

import java.util.List;
import java.util.Optional;

public interface ProjectService {

    ProjectResponseDTO createProject(ProjectRequestDTO dto);

    ProjectResponseDTO updateProject(Long id, ProjectRequestDTO dto);

    boolean deleteProject(Long id);

    List<ProjectResponseDTO> findAllProjects();

    Optional<ProjectResponseDTO> findProjectById(Long id);

    List<ProjectResponseDTO> findProjectsByMemberId(Long userId);

    ProjectResponseDTO addMemberToProject(Long projectId, Long userId);

    ProjectResponseDTO removeMemberFromProject(Long projectId, Long userId);
}
