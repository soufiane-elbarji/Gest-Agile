package ma.ensa.gestagile.service;

import ma.ensa.gestagile.entity.Project;

import java.util.List;
import java.util.Optional;

public interface ProjectService {
    Project createProject(Project project);

    Project updateProject(Long id, Project project);

    boolean deleteProject(Long id);

    List<Project> findAllProjects();

    Optional<Project> findProjectById(Long id);

    List<Project> findProjectsByMemberId(Long userId);

    Project addMemberToProject(Long projectId, Long userId);

    Project removeMemberFromProject(Long projectId, Long userId);
}
