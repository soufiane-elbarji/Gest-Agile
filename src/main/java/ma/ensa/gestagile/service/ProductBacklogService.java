package ma.ensa.gestagile.service;

import ma.ensa.gestagile.dto.request.ProductBacklogRequestDTO;
import ma.ensa.gestagile.dto.response.ProductBacklogResponseDTO;
import ma.ensa.gestagile.dto.response.UserStoryResponseDTO;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.Status;

import java.util.List;
import java.util.Optional;

public interface ProductBacklogService {

    ProductBacklogResponseDTO createProductBacklog(Long projectId, ProductBacklogRequestDTO dto);

    ProductBacklogResponseDTO updateProductBacklog(Long id, ProductBacklogRequestDTO dto);

    boolean deleteProductBacklog(Long id);

    List<ProductBacklogResponseDTO> findAllProductBacklogs();

    Optional<ProductBacklogResponseDTO> findProductBacklogById(Long id);

    Optional<ProductBacklogResponseDTO> findProductBacklogByProjectId(Long projectId);

    List<UserStoryResponseDTO> getPrioritizedStories(Long backlogId);

    List<UserStoryResponseDTO> getUnassignedStories(Long backlogId);

    List<UserStoryResponseDTO> filterStoriesByPriority(Long backlogId, Priority priority);

    List<UserStoryResponseDTO> filterStoriesByStatus(Long backlogId, Status status);
}
