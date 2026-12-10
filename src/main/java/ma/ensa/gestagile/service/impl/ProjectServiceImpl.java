package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.ProjectRepository;
import ma.ensa.gestagile.dao.UserRepository;
import ma.ensa.gestagile.entity.ProductBacklog;
import ma.ensa.gestagile.entity.Project;
import ma.ensa.gestagile.entity.User;
import ma.ensa.gestagile.service.EpicService;
import ma.ensa.gestagile.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final EpicService epicService;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            UserRepository userRepository,
            EpicService epicService) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.epicService = epicService;
    }

    @Override
    public Project createProject(Project project) {
        if (project.getName() == null || project.getName().isBlank()) {
            throw new IllegalArgumentException("Project name cannot be empty");
        }
        if (project.getStartDate() == null) {
            project.setStartDate(LocalDate.now());
        }
        if (project.getMembers() == null) {
            project.setMembers(new HashSet<>());
        }

        ProductBacklog backlog = project.getProductBacklog();
        if (backlog == null) {
            backlog = new ProductBacklog();
            backlog.setName(project.getName() + " - Product Backlog");
        }
        backlog.setProject(project);
        project.setProductBacklog(backlog);

        Project savedProject = projectRepository.save(project);

        epicService.getOrCreateDefaultEpic(savedProject.getProductBacklog());

        return savedProject;
    }

    @Override
    public Project updateProject(Long id, Project project) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + id));

        if (project.getName() != null && !project.getName().isBlank()) {
            existing.setName(project.getName());
        }
        existing.setDescription(project.getDescription());
        if (project.getStartDate() != null) {
            existing.setStartDate(project.getStartDate());
        }

        return projectRepository.save(existing);
    }

    @Override
    public boolean deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            return false;
        }
        projectRepository.deleteById(id);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> findAllProjects() {
        return projectRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Project> findProjectById(Long id) {
        return projectRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Project> findProjectsByMemberId(Long userId) {
        return projectRepository.findByMembersId(userId);
    }

    @Override
    public Project addMemberToProject(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        if (project.getMembers() == null) {
            project.setMembers(new HashSet<>());
        }
        project.getMembers().add(user);
        return projectRepository.save(project);
    }

    @Override
    public Project removeMemberFromProject(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));

        if (project.getMembers() != null) {
            project.getMembers().removeIf(member -> member.getId().equals(userId));
        }
        return projectRepository.save(project);
    }
}