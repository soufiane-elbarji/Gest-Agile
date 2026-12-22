package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.EpicRepository;
import ma.ensa.gestagile.dao.ProductBacklogRepository;
import ma.ensa.gestagile.dao.UserStoryRepository;
import ma.ensa.gestagile.dto.request.EpicRequestDTO;
import ma.ensa.gestagile.dto.response.EpicResponseDTO;
import ma.ensa.gestagile.entity.Epic;
import ma.ensa.gestagile.entity.ProductBacklog;
import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.enums.Role;
import ma.ensa.gestagile.mapper.EpicMapper;
import ma.ensa.gestagile.security.ProjectAuthorizationService;
import ma.ensa.gestagile.service.EpicService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EpicServiceImpl implements EpicService {

    private final EpicRepository epicRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final UserStoryRepository userStoryRepository;
    private final EpicMapper epicMapper;
    private final ProjectAuthorizationService authorizationService;

    public EpicServiceImpl(
            EpicRepository epicRepository,
            ProductBacklogRepository productBacklogRepository,
            UserStoryRepository userStoryRepository,
            EpicMapper epicMapper,
            ProjectAuthorizationService authorizationService) {
        this.epicRepository = epicRepository;
        this.productBacklogRepository = productBacklogRepository;
        this.userStoryRepository = userStoryRepository;
        this.epicMapper = epicMapper;
        this.authorizationService = authorizationService;
    }

    @Override
    public EpicResponseDTO createEpic(Long productBacklogId, EpicRequestDTO dto) {
        if (dto == null || dto.getTitle() == null || dto.getTitle().isBlank()) {
            throw new IllegalArgumentException("Epic title cannot be empty");
        }

        ProductBacklog backlog = productBacklogRepository.findById(productBacklogId)
                .orElseThrow(() -> new EntityNotFoundException("ProductBacklog not found with id: " + productBacklogId));
        authorizationService.checkRole(backlog.getProject().getId(), Role.PRODUCT_OWNER);

        Epic epic = epicMapper.toEntity(dto);
        epic.setProductBacklog(backlog);
        epic.setDefaultEpic(false);

        Epic saved = epicRepository.save(epic);
        return epicMapper.toResponseDTO(saved);
    }

    @Override
    public EpicResponseDTO updateEpic(Long id, EpicRequestDTO dto) {
        Epic existing = epicRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Epic not found with id: " + id));
        authorizationService.checkRole(existing.getProductBacklog().getProject().getId(), Role.PRODUCT_OWNER);

        if (existing.isDefaultEpic()) {
            throw new IllegalStateException("Cannot modify the default common epic");
        }
        if (dto.getTitle() != null && dto.getTitle().isBlank()) {
            throw new IllegalArgumentException("Epic title cannot be blank");
        }

        epicMapper.updateEntityFromDto(dto, existing);
        Epic saved = epicRepository.save(existing);
        return epicMapper.toResponseDTO(saved);
    }

    @Override
    public boolean deleteEpic(Long id) {
        Optional<Epic> epicOptional = epicRepository.findById(id);
        if (epicOptional.isEmpty()) {
            return false;
        }

        Epic epic = epicOptional.get();
        authorizationService.checkRole(epic.getProductBacklog().getProject().getId(), Role.PRODUCT_OWNER);
        if (epic.isDefaultEpic()) {
            throw new IllegalStateException("Cannot delete the default common epic");
        }

        Epic defaultEpic = getOrCreateDefaultEpic(epic.getProductBacklog());
        List<UserStory> stories = userStoryRepository.findByEpicId(id);
        stories.forEach(story -> story.setEpic(defaultEpic));
        userStoryRepository.saveAll(stories);

        epicRepository.delete(epic);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EpicResponseDTO> findAllEpics() {
        Long currentUserId = authorizationService.getCurrentUserId();
        List<Epic> accessible = epicRepository.findAll().stream()
                .filter(e -> e.getProductBacklog() != null
                        && e.getProductBacklog().getProject() != null
                        && authorizationService.isMember(currentUserId, e.getProductBacklog().getProject().getId()))
                .toList();
        return epicMapper.toResponseDTOList(accessible);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EpicResponseDTO> findEpicsByProductBacklog(Long productBacklogId) {
        ProductBacklog backlog = productBacklogRepository.findById(productBacklogId)
                .orElseThrow(() -> new EntityNotFoundException("ProductBacklog not found with id: " + productBacklogId));
        authorizationService.checkMember(backlog.getProject().getId());
        return epicMapper.toResponseDTOList(epicRepository.findByProductBacklogId(productBacklogId));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EpicResponseDTO> findEpicById(Long id) {
        Optional<Epic> epic = epicRepository.findById(id);
        epic.ifPresent(e -> authorizationService.checkMember(e.getProductBacklog().getProject().getId()));
        return epic.map(epicMapper::toResponseDTO);
    }

    @Override
    public Epic getOrCreateDefaultEpic(ProductBacklog productBacklog) {
        return epicRepository.findByProductBacklogIdAndDefaultEpicTrue(productBacklog.getId())
                .orElseGet(() -> {
                    ProductBacklog managedBacklog = productBacklogRepository.findById(productBacklog.getId())
                            .orElseThrow(() -> new EntityNotFoundException("ProductBacklog not found"));
                    Epic defaultEpic = new Epic();
                    defaultEpic.setTitle("General");
                    defaultEpic.setDescription("Default epic for user stories without a specific epic");
                    defaultEpic.setDefaultEpic(true);
                    defaultEpic.setProductBacklog(managedBacklog);
                    return epicRepository.save(defaultEpic);
                });
    }
}
