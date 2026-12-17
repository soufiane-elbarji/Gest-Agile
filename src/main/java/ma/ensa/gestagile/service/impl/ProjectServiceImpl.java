package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.ProjectRepository;
import ma.ensa.gestagile.dao.UserRepository;
import ma.ensa.gestagile.dto.request.ProjectRequestDTO;
import ma.ensa.gestagile.dto.response.ProjectResponseDTO;
import ma.ensa.gestagile.entity.ProductBacklog;
import ma.ensa.gestagile.entity.Project;
import ma.ensa.gestagile.entity.User;
import ma.ensa.gestagile.mapper.ProjectMapper;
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
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            UserRepository userRepository,
            EpicService epicService,
            ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
        this.epicService = epicService;
        this.projectMapper = projectMapper;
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
        projectRepository.deleteById(id);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> findAllProjects() {
        return projectMapper.toResponseDTOList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjectResponseDTO> findProjectById(Long id) {
        return projectRepository.findById(id).map(projectMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> findProjectsByMemberId(Long userId) {
        return projectMapper.toResponseDTOList(projectRepository.findByMembersId(userId));
    }

    @Override
    public ProjectResponseDTO addMemberToProject(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        if (project.getMembers() == null) {
            project.setMembers(new HashSet<>());
        }
        project.getMembers().add(user);

        Project saved = projectRepository.save(project);
        return projectMapper.toResponseDTO(saved);
    }

    @Override
    public ProjectResponseDTO removeMemberFromProject(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));

        if (project.getMembers() != null) {
            project.getMembers().removeIf(member -> member.getId().equals(userId));
        }

        Project saved = projectRepository.save(project);
        return projectMapper.toResponseDTO(saved);
    }
}
