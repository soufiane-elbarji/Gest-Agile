package ma.ensa.gestagile.service;

import ma.ensa.gestagile.entity.ProductBacklog;
import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.Status;

import java.util.List;
import java.util.Optional;

public interface ProductBacklogService {
    ProductBacklog createProductBacklog(Long projectId, ProductBacklog productBacklog);

    ProductBacklog updateProductBacklog(Long id, ProductBacklog productBacklog);

    boolean deleteProductBacklog(Long id);

    List<ProductBacklog> findAllProductBacklogs();

    Optional<ProductBacklog> findProductBacklogById(Long id);

    Optional<ProductBacklog> findProductBacklogByProjectId(Long projectId);

    List<UserStory> getPrioritizedStories(Long backlogId);

    List<UserStory> getUnassignedStories(Long backlogId);

    List<UserStory> filterStoriesByPriority(Long backlogId, Priority priority);

    List<UserStory> filterStoriesByStatus(Long backlogId, Status status);
}
