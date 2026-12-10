package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.ProductBacklogRepository;
import ma.ensa.gestagile.dao.ProjectRepository;
import ma.ensa.gestagile.dao.UserStoryRepository;
import ma.ensa.gestagile.entity.ProductBacklog;
import ma.ensa.gestagile.entity.Project;
import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.Status;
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

    public ProductBacklogServiceImpl(
            ProductBacklogRepository productBacklogRepository,
            ProjectRepository projectRepository,
            UserStoryRepository userStoryRepository,
            EpicService epicService) {
        this.productBacklogRepository = productBacklogRepository;
        this.projectRepository = projectRepository;
        this.userStoryRepository = userStoryRepository;
        this.epicService = epicService;
    }

    @Override
    public ProductBacklog createProductBacklog(Long projectId, ProductBacklog productBacklog) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));

        if (productBacklogRepository.findByProjectId(projectId).isPresent()) {
            throw new IllegalStateException("Project already has a ProductBacklog: " + projectId);
        }

        ProductBacklog toCreate = productBacklog != null ? productBacklog : new ProductBacklog();
        if (toCreate.getName() == null || toCreate.getName().isBlank()) {
            toCreate.setName(project.getName() + " - Product Backlog");
        }
        toCreate.setProject(project);
        project.setProductBacklog(toCreate);

        ProductBacklog saved = productBacklogRepository.save(toCreate);
        epicService.getOrCreateDefaultEpic(saved);
        return saved;
    }

    @Override
    public ProductBacklog updateProductBacklog(Long id, ProductBacklog productBacklog) {
        ProductBacklog existing = productBacklogRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ProductBacklog not found with id: " + id));

        if (productBacklog.getName() == null || productBacklog.getName().isBlank()) {
            throw new IllegalArgumentException("ProductBacklog name cannot be empty");
        }
        existing.setName(productBacklog.getName());
        return productBacklogRepository.save(existing);
    }

    @Override
    public boolean deleteProductBacklog(Long id) {
        Optional<ProductBacklog> existing = productBacklogRepository.findById(id);
        if (existing.isEmpty()) {
            return false;
        }
        ProductBacklog backlog = existing.get();
        if (backlog.getProject() != null) {
            backlog.getProject().setProductBacklog(null);
        }
        productBacklogRepository.delete(backlog);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductBacklog> findAllProductBacklogs() {
        return productBacklogRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductBacklog> findProductBacklogById(Long id) {
        return productBacklogRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductBacklog> findProductBacklogByProjectId(Long projectId) {
        return productBacklogRepository.findByProjectId(projectId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStory> getPrioritizedStories(Long backlogId) {
        ensureBacklogExists(backlogId);
        return sortByPriority(userStoryRepository.findByProductBacklogId(backlogId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStory> getUnassignedStories(Long backlogId) {
        ensureBacklogExists(backlogId);
        return sortByPriority(userStoryRepository.findByProductBacklogIdAndSprintBacklogIsNull(backlogId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStory> filterStoriesByPriority(Long backlogId, Priority priority) {
        ensureBacklogExists(backlogId);
        if (priority == null) {
            throw new IllegalArgumentException("Priority filter cannot be null");
        }
        return userStoryRepository.findByProductBacklogIdAndPriority(backlogId, priority);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStory> filterStoriesByStatus(Long backlogId, Status status) {
        ensureBacklogExists(backlogId);
        if (status == null) {
            throw new IllegalArgumentException("Status filter cannot be null");
        }
        return userStoryRepository.findByProductBacklogIdAndStatus(backlogId, status);
    }

    private void ensureBacklogExists(Long id) {
        if (!productBacklogRepository.existsById(id)) {
            throw new EntityNotFoundException("ProductBacklog not found with id: " + id);
        }
    }

    private List<UserStory> sortByPriority(List<UserStory> stories) {
        return stories.stream()
                .sorted(Comparator.comparing(
                        UserStory::getPriority,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }
}
