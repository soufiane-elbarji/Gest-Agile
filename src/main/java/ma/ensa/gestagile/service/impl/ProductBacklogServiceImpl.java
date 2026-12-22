package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.ProductBacklogRepository;
import ma.ensa.gestagile.dao.ProjectRepository;
import ma.ensa.gestagile.dao.UserStoryRepository;
import ma.ensa.gestagile.dto.request.ProductBacklogRequestDTO;
import ma.ensa.gestagile.dto.response.ProductBacklogResponseDTO;
import ma.ensa.gestagile.dto.response.UserStoryResponseDTO;
import ma.ensa.gestagile.entity.ProductBacklog;
import ma.ensa.gestagile.entity.Project;
import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.Role;
import ma.ensa.gestagile.enums.Status;
import ma.ensa.gestagile.mapper.ProductBacklogMapper;
import ma.ensa.gestagile.mapper.UserStoryMapper;
import ma.ensa.gestagile.security.ProjectAuthorizationService;
import ma.ensa.gestagile.service.EpicService;
import ma.ensa.gestagile.service.ProductBacklogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductBacklogServiceImpl implements ProductBacklogService {

    private final ProductBacklogRepository productBacklogRepository;
    private final ProjectRepository projectRepository;
    private final UserStoryRepository userStoryRepository;
    private final EpicService epicService;
    private final ProductBacklogMapper productBacklogMapper;
    private final UserStoryMapper userStoryMapper;
    private final ProjectAuthorizationService authorizationService;

    public ProductBacklogServiceImpl(
            ProductBacklogRepository productBacklogRepository,
            ProjectRepository projectRepository,
            UserStoryRepository userStoryRepository,
            EpicService epicService,
            ProductBacklogMapper productBacklogMapper,
            UserStoryMapper userStoryMapper,
            ProjectAuthorizationService authorizationService) {
        this.productBacklogRepository = productBacklogRepository;
        this.projectRepository = projectRepository;
        this.userStoryRepository = userStoryRepository;
        this.epicService = epicService;
        this.productBacklogMapper = productBacklogMapper;
        this.userStoryMapper = userStoryMapper;
        this.authorizationService = authorizationService;
    }

    @Override
    public ProductBacklogResponseDTO createProductBacklog(Long projectId, ProductBacklogRequestDTO dto) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));
        authorizationService.checkRole(projectId, Role.PRODUCT_OWNER, Role.SCRUM_MASTER);

        if (productBacklogRepository.findByProjectId(projectId).isPresent()) {
            throw new IllegalStateException("Project already has a ProductBacklog: " + projectId);
        }

        ProductBacklog toCreate = dto != null ? productBacklogMapper.toEntity(dto) : new ProductBacklog();
        if (toCreate.getName() == null || toCreate.getName().isBlank()) {
            toCreate.setName(project.getName() + " - Product Backlog");
        }
        toCreate.setProject(project);
        project.setProductBacklog(toCreate);

        ProductBacklog saved = productBacklogRepository.save(toCreate);
        epicService.getOrCreateDefaultEpic(saved);
        return productBacklogMapper.toResponseDTO(saved);
    }

    @Override
    public ProductBacklogResponseDTO updateProductBacklog(Long id, ProductBacklogRequestDTO dto) {
        ProductBacklog existing = productBacklogRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ProductBacklog not found with id: " + id));
        authorizationService.checkRole(existing.getProject().getId(), Role.PRODUCT_OWNER);

        if (dto == null || dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("ProductBacklog name cannot be empty");
        }

        productBacklogMapper.updateEntityFromDto(dto, existing);
        ProductBacklog saved = productBacklogRepository.save(existing);
        return productBacklogMapper.toResponseDTO(saved);
    }

    @Override
    public boolean deleteProductBacklog(Long id) {
        Optional<ProductBacklog> existing = productBacklogRepository.findById(id);
        if (existing.isEmpty()) {
            return false;
        }
        ProductBacklog backlog = existing.get();
        authorizationService.checkRole(backlog.getProject().getId(), Role.PRODUCT_OWNER, Role.SCRUM_MASTER);
        if (backlog.getProject() != null) {
            backlog.getProject().setProductBacklog(null);
        }
        productBacklogRepository.delete(backlog);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductBacklogResponseDTO> findAllProductBacklogs() {
        Long currentUserId = authorizationService.getCurrentUserId();
        List<ProductBacklog> accessible = productBacklogRepository.findAll().stream()
                .filter(b -> b.getProject() != null && authorizationService.isMember(currentUserId, b.getProject().getId()))
                .toList();
        return productBacklogMapper.toResponseDTOList(accessible);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductBacklogResponseDTO> findProductBacklogById(Long id) {
        Optional<ProductBacklog> backlog = productBacklogRepository.findById(id);
        backlog.ifPresent(b -> authorizationService.checkMember(b.getProject().getId()));
        return backlog.map(productBacklogMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductBacklogResponseDTO> findProductBacklogByProjectId(Long projectId) {
        Optional<ProductBacklog> backlog = productBacklogRepository.findByProjectId(projectId);
        backlog.ifPresent(b -> authorizationService.checkMember(projectId));
        return backlog.map(productBacklogMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStoryResponseDTO> getPrioritizedStories(Long backlogId) {
        ensureBacklogExists(backlogId);
        List<UserStory> sorted = sortByPriority(userStoryRepository.findByProductBacklogId(backlogId));
        return userStoryMapper.toResponseDTOList(sorted);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStoryResponseDTO> getUnassignedStories(Long backlogId) {
        ensureBacklogExists(backlogId);
        List<UserStory> sorted = sortByPriority(userStoryRepository.findByProductBacklogIdAndSprintBacklogIsNull(backlogId));
        return userStoryMapper.toResponseDTOList(sorted);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStoryResponseDTO> filterStoriesByPriority(Long backlogId, Priority priority) {
        ensureBacklogExists(backlogId);
        if (priority == null) {
            throw new IllegalArgumentException("Priority filter cannot be null");
        }
        return userStoryMapper.toResponseDTOList(
                userStoryRepository.findByProductBacklogIdAndPriority(backlogId, priority));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStoryResponseDTO> filterStoriesByStatus(Long backlogId, Status status) {
        ensureBacklogExists(backlogId);
        if (status == null) {
            throw new IllegalArgumentException("Status filter cannot be null");
        }
        return userStoryMapper.toResponseDTOList(
                userStoryRepository.findByProductBacklogIdAndStatus(backlogId, status));
    }

    private void ensureBacklogExists(Long id) {
        ProductBacklog backlog = productBacklogRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ProductBacklog not found with id: " + id));
        authorizationService.checkMember(backlog.getProject().getId());
    }

    private List<UserStory> sortByPriority(List<UserStory> stories) {
        return stories.stream()
                .sorted(Comparator.comparing(
                        UserStory::getPriority,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }
}
