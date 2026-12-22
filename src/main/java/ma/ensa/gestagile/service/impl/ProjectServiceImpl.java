package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.ProjectMemberRepository;
import ma.ensa.gestagile.dao.ProjectRepository;
import ma.ensa.gestagile.dao.UserRepository;
import ma.ensa.gestagile.dto.request.ProjectMemberRequestDTO;
import ma.ensa.gestagile.dto.request.ProjectRequestDTO;
import ma.ensa.gestagile.dto.response.ProjectMemberResponseDTO;
import ma.ensa.gestagile.dto.response.ProjectResponseDTO;
import ma.ensa.gestagile.entity.ProductBacklog;
import ma.ensa.gestagile.entity.Project;
import ma.ensa.gestagile.entity.ProjectMember;
import ma.ensa.gestagile.entity.User;
import ma.ensa.gestagile.enums.Role;
import ma.ensa.gestagile.mapper.ProjectMapper;
import ma.ensa.gestagile.mapper.ProjectMemberMapper;
import ma.ensa.gestagile.security.ProjectAuthorizationService;
import ma.ensa.gestagile.service.EpicService;
import ma.ensa.gestagile.service.ProjectService;
import org.springframework.security.access.AccessDeniedException;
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
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final EpicService epicService;
    private final ProjectMapper projectMapper;
    private final ProjectMemberMapper projectMemberMapper;
    private final ProjectAuthorizationService authorizationService;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            UserRepository userRepository,
            EpicService epicService,
            ProjectMapper projectMapper,
            ProjectMemberMapper projectMemberMapper,
            ProjectAuthorizationService authorizationService) {
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.userRepository = userRepository;
        this.epicService = epicService;
        this.projectMapper = projectMapper;
        this.projectMemberMapper = projectMemberMapper;
        this.authorizationService = authorizationService;
    }

    @Override
    public ProjectResponseDTO createProject(ProjectRequestDTO dto) {
        if (dto == null || dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("Project name cannot be empty");
        }

        Project project = projectMapper.toEntity(dto);
        if (project.getStartDate() == null) {
            project.setStartDate(LocalDate.now());
        }
        project.setMembers(new HashSet<>());
        
        Long currentUserId = authorizationService.getCurrentUserId();
        User creator = userRepository.findById(currentUserId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + currentUserId));

        ProjectMember creatorMembership = new ProjectMember();
        creatorMembership.setProject(project);
        creatorMembership.setUser(creator);
        creatorMembership.setRole(Role.SCRUM_MASTER);
        project.getMembers().add(creatorMembership);

        ProductBacklog backlog = new ProductBacklog();
        backlog.setName(project.getName() + " - Product Backlog");
        backlog.setProject(project);
        project.setProductBacklog(backlog);

        Project savedProject = projectRepository.save(project);
        epicService.getOrCreateDefaultEpic(savedProject.getProductBacklog());

        return projectMapper.toResponseDTO(savedProject);
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, ProjectRequestDTO dto) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + id));

        authorizationService.checkRole(id, Role.SCRUM_MASTER, Role.PRODUCT_OWNER);

        if (dto.getName() != null && dto.getName().isBlank()) {
            throw new IllegalArgumentException("Project name cannot be blank");
        }

        projectMapper.updateEntityFromDto(dto, existing);
        Project saved = projectRepository.save(existing);
        return projectMapper.toResponseDTO(saved);
    }

    @Override
    public boolean deleteProject(Long id) {
        if (!projectRepository.existsById(id)) {
            return false;
        }
        authorizationService.checkRole(id, Role.SCRUM_MASTER);
        projectRepository.deleteById(id);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> findAllProjects() {
        Long currentUserId = authorizationService.getCurrentUserId();
        return projectMapper.toResponseDTOList(projectRepository.findByMembersUserId(currentUserId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponseDTO> findProjectById(Long id) {
        Optional<Project> project = projectRepository.findById(id);
        project.ifPresent(p -> authorizationService.checkMember(p.getId()));
        return project.map(projectMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> findProjectsByMemberId(Long userId) {
        if (!authorizationService.getCurrentUserId().equals(userId)) {
            throw new AccessDeniedException(
                    "Vous ne pouvez consulter que vos propres projets");
        }
        return projectMapper.toResponseDTOList(projectRepository.findByMembersUserId(userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectMemberResponseDTO> findProjectMembers(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new EntityNotFoundException("Project not found with id: " + projectId);
        }
        authorizationService.checkMember(projectId);
        return projectMemberMapper.toResponseDTOList(projectMemberRepository.findByProjectId(projectId));
    }

    @Override
    public ProjectResponseDTO addMemberToProject(Long projectId, ProjectMemberRequestDTO dto) {
        if (dto == null || dto.getUserId() == null || dto.getRole() == null) {
            throw new IllegalArgumentException("userId and role are required to add a project member");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));
        authorizationService.checkRole(projectId, Role.SCRUM_MASTER);

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + dto.getUserId()));

        if (projectMemberRepository.existsByProjectIdAndUserId(projectId, dto.getUserId())) {
            throw new IllegalStateException(
                    "User " + dto.getUserId() + " already has a role in project " + projectId);
        }

        ProjectMember membership = new ProjectMember();
        membership.setProject(project);
        membership.setUser(user);
        membership.setRole(dto.getRole());

        if (project.getMembers() == null) {
            project.setMembers(new HashSet<>());
        }
        project.getMembers().add(membership);

        Project saved = projectRepository.save(project);
        return projectMapper.toResponseDTO(saved);
    }

    @Override
    public ProjectResponseDTO updateMemberRole(Long projectId, Long userId, Role newRole) {
        if (newRole == null) {
            throw new IllegalArgumentException("New role cannot be null");
        }
        if (!projectRepository.existsById(projectId)) {
            throw new EntityNotFoundException("Project not found with id: " + projectId);
        }
        authorizationService.checkRole(projectId, Role.SCRUM_MASTER);

        ProjectMember membership = projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User " + userId + " is not a member of project " + projectId));

        if (membership.getRole() == Role.SCRUM_MASTER && newRole != Role.SCRUM_MASTER
                && projectMemberRepository.findByProjectIdAndRole(projectId, Role.SCRUM_MASTER).size() <= 1) {
            throw new IllegalStateException(
                    "Cannot change role of the only Scrum Master of project " + projectId);
        }

        membership.setRole(newRole);
        projectMemberRepository.save(membership);

        return projectMapper.toResponseDTO(membership.getProject());
    }

    @Override
    public void removeMemberFromProject(Long projectId, Long userId) {
        if (!projectRepository.existsById(projectId)) {
            throw new EntityNotFoundException("Project not found with id: " + projectId);
        }
        authorizationService.checkRole(projectId, Role.SCRUM_MASTER);

        ProjectMember membership = projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User " + userId + " is not a member of project " + projectId));

        if (membership.getRole() == Role.SCRUM_MASTER
                && projectMemberRepository.findByProjectIdAndRole(projectId, Role.SCRUM_MASTER).size() <= 1) {
            throw new IllegalStateException(
                    "Cannot remove the only Scrum Master of project " + projectId + "; assign another Scrum Master first");
        }

        if (membership.getProject() != null && membership.getProject().getMembers() != null) {
            membership.getProject().getMembers().remove(membership);
        }
        projectMemberRepository.delete(membership);
    }
}
