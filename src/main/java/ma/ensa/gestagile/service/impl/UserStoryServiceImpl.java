package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.EpicRepository;
import ma.ensa.gestagile.dao.ProductBacklogRepository;
import ma.ensa.gestagile.dao.SprintBacklogRepository;
import ma.ensa.gestagile.dao.UserStoryRepository;
import ma.ensa.gestagile.dto.request.UserStoryRequestDTO;
import ma.ensa.gestagile.dto.response.UserStoryResponseDTO;
import ma.ensa.gestagile.entity.Epic;
import ma.ensa.gestagile.entity.ProductBacklog;
import ma.ensa.gestagile.entity.SprintBacklog;
import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.Role;
import ma.ensa.gestagile.enums.SprintStatus;
import ma.ensa.gestagile.enums.Status;
import ma.ensa.gestagile.mapper.UserStoryMapper;
import ma.ensa.gestagile.security.ProjectAuthorizationService;
import ma.ensa.gestagile.service.EpicService;
import ma.ensa.gestagile.service.UserStoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserStoryServiceImpl implements UserStoryService {

    private final UserStoryRepository userStoryRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final EpicRepository epicRepository;
    private final SprintBacklogRepository sprintBacklogRepository;
    private final EpicService epicService;
    private final UserStoryMapper userStoryMapper;
    private final ProjectAuthorizationService authorizationService;

    public UserStoryServiceImpl(
            UserStoryRepository userStoryRepository,
            ProductBacklogRepository productBacklogRepository,
            EpicRepository epicRepository,
            SprintBacklogRepository sprintBacklogRepository,
            EpicService epicService,
            UserStoryMapper userStoryMapper,
            ProjectAuthorizationService authorizationService) {
        this.userStoryRepository = userStoryRepository;
        this.productBacklogRepository = productBacklogRepository;
        this.epicRepository = epicRepository;
        this.sprintBacklogRepository = sprintBacklogRepository;
        this.epicService = epicService;
        this.userStoryMapper = userStoryMapper;
        this.authorizationService = authorizationService;
    }

    @Override
    public UserStoryResponseDTO createUserStory(Long productBacklogId, UserStoryRequestDTO dto) {
        if (dto == null || dto.getTitle() == null || dto.getTitle().isBlank()) {
            throw new IllegalArgumentException("UserStory title cannot be empty");
        }

        ProductBacklog backlog = productBacklogRepository.findById(productBacklogId)
                .orElseThrow(() -> new EntityNotFoundException("ProductBacklog not found with id: " + productBacklogId));
        authorizationService.checkRole(backlog.getProject().getId(), Role.PRODUCT_OWNER);

        UserStory userStory = userStoryMapper.toEntity(dto);
        userStory.setProductBacklog(backlog);

        if (userStory.getStatus() == null) {
            userStory.setStatus(Status.TO_DO);
        }
        if (userStory.getPriority() == null) {
            userStory.setPriority(Priority.SHOULD_HAVE);
        }

        if (dto.getEpicId() != null) {
            Epic epic = getEpicOrThrow(dto.getEpicId());
            validateSameBacklog(backlog, epic);
            userStory.setEpic(epic);
        } else {
            userStory.setEpic(epicService.getOrCreateDefaultEpic(backlog));
        }

        if (dto.getSprintBacklogId() != null) {
            SprintBacklog sprint = getSprintOrThrow(dto.getSprintBacklogId());
            validateSprintAssignment(backlog, sprint);
            userStory.setSprintBacklog(sprint);
        } else {
            userStory.setSprintBacklog(null);
        }

        UserStory saved = userStoryRepository.save(userStory);
        return userStoryMapper.toResponseDTO(saved);
    }

    @Override
    public UserStoryResponseDTO updateUserStory(Long id, UserStoryRequestDTO dto) {
        UserStory existing = getUserStoryOrThrow(id);
        authorizationService.checkRole(getProjectId(existing), Role.PRODUCT_OWNER);

        if (dto.getTitle() != null && dto.getTitle().isBlank()) {
            throw new IllegalArgumentException("UserStory title cannot be blank");
        }

        userStoryMapper.updateEntityFromDto(dto, existing);

        if (dto.getEpicId() != null) {
            Epic epic = getEpicOrThrow(dto.getEpicId());
            validateSameBacklog(existing.getProductBacklog(), epic);
            existing.setEpic(epic);
        }

        if (dto.getSprintBacklogId() != null) {
            SprintBacklog sprint = getSprintOrThrow(dto.getSprintBacklogId());
            validateSprintAssignment(existing.getProductBacklog(), sprint);
            existing.setSprintBacklog(sprint);
            if (existing.getTasks() != null) {
                existing.getTasks().forEach(task -> task.setSprintBacklog(sprint));
            }
        }

        UserStory saved = userStoryRepository.save(existing);
        return userStoryMapper.toResponseDTO(saved);
    }

    @Override
    public boolean deleteUserStory(Long id) {
        Optional<UserStory> story = userStoryRepository.findById(id);
        if (story.isEmpty()) {
            return false;
        }
        authorizationService.checkRole(getProjectId(story.get()), Role.PRODUCT_OWNER);
        userStoryRepository.delete(story.get());
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStoryResponseDTO> findAllUserStories() {
        Long currentUserId = authorizationService.getCurrentUserId();
        List<UserStory> accessible = userStoryRepository.findAll().stream()
                .filter(s -> s.getProductBacklog() != null
                        && s.getProductBacklog().getProject() != null
                        && authorizationService.isMember(currentUserId, getProjectId(s)))
                .toList();
        return userStoryMapper.toResponseDTOList(accessible);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserStoryResponseDTO> findUserStoryById(Long id) {
        Optional<UserStory> story = userStoryRepository.findById(id);
        story.ifPresent(s -> authorizationService.checkMember(getProjectId(s)));
        return story.map(userStoryMapper::toResponseDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStoryResponseDTO> findUserStoriesByProductBacklog(Long productBacklogId) {
        ProductBacklog backlog = productBacklogRepository.findById(productBacklogId)
                .orElseThrow(() -> new EntityNotFoundException("ProductBacklog not found with id: " + productBacklogId));
        authorizationService.checkMember(backlog.getProject().getId());
        return userStoryMapper.toResponseDTOList(userStoryRepository.findByProductBacklogId(productBacklogId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStoryResponseDTO> findUserStoriesByEpic(Long epicId) {
        Epic epic = getEpicOrThrow(epicId);
        authorizationService.checkMember(epic.getProductBacklog().getProject().getId());
        return userStoryMapper.toResponseDTOList(userStoryRepository.findByEpicId(epicId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStoryResponseDTO> findUserStoriesBySprintBacklog(Long sprintBacklogId) {
        SprintBacklog sprint = getSprintOrThrow(sprintBacklogId);
        authorizationService.checkMember(sprint.getProject().getId());
        return userStoryMapper.toResponseDTOList(userStoryRepository.findBySprintBacklogId(sprintBacklogId));
    }

    @Override
    public UserStoryResponseDTO updateStatus(Long id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        UserStory story = getUserStoryOrThrow(id);
        authorizationService.checkRole(getProjectId(story), Role.DEVELOPER, Role.SCRUM_MASTER);
        story.setStatus(status);
        return userStoryMapper.toResponseDTO(userStoryRepository.save(story));
    }

    @Override
    public UserStoryResponseDTO updatePriority(Long id, Priority priority) {
        if (priority == null) {
            throw new IllegalArgumentException("Priority cannot be null");
        }
        UserStory story = getUserStoryOrThrow(id);
        authorizationService.checkRole(getProjectId(story), Role.PRODUCT_OWNER);
        story.setPriority(priority);
        return userStoryMapper.toResponseDTO(userStoryRepository.save(story));
    }

    @Override
    public UserStoryResponseDTO assignToEpic(Long userStoryId, Long epicId) {
        UserStory story = getUserStoryOrThrow(userStoryId);
        authorizationService.checkRole(getProjectId(story), Role.PRODUCT_OWNER);
        Epic epic = getEpicOrThrow(epicId);

        validateSameBacklog(story.getProductBacklog(), epic);
        story.setEpic(epic);
        return userStoryMapper.toResponseDTO(userStoryRepository.save(story));
    }

    @Override
    public UserStoryResponseDTO assignToSprint(Long userStoryId, Long sprintBacklogId) {
        UserStory story = getUserStoryOrThrow(userStoryId);
        authorizationService.checkRole(getProjectId(story), Role.SCRUM_MASTER);
        SprintBacklog sprint = getSprintOrThrow(sprintBacklogId);

        validateSprintAssignment(story.getProductBacklog(), sprint);
        story.setSprintBacklog(sprint);

        if (story.getTasks() != null) {
            story.getTasks().forEach(task -> task.setSprintBacklog(sprint));
        }

        return userStoryMapper.toResponseDTO(userStoryRepository.save(story));
    }

    @Override
    public UserStoryResponseDTO removeFromSprint(Long userStoryId) {
        UserStory story = getUserStoryOrThrow(userStoryId);
        authorizationService.checkRole(getProjectId(story), Role.SCRUM_MASTER);

        if (story.getSprintBacklog() != null && story.getSprintBacklog().getStatus() == SprintStatus.CLOSED) {
            throw new IllegalStateException("Cannot remove a UserStory from a closed Sprint");
        }

        story.setSprintBacklog(null);
        if (story.getTasks() != null) {
            story.getTasks().forEach(task -> task.setSprintBacklog(null));
        }

        return userStoryMapper.toResponseDTO(userStoryRepository.save(story));
    }

    private Long getProjectId(UserStory story) {
        return story.getProductBacklog().getProject().getId();
    }

    private UserStory getUserStoryOrThrow(Long id) {
        return userStoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("UserStory not found with id: " + id));
    }

    private Epic getEpicOrThrow(Long id) {
        return epicRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Epic not found with id: " + id));
    }

    private SprintBacklog getSprintOrThrow(Long id) {
        return sprintBacklogRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("SprintBacklog not found with id: " + id));
    }

    private void validateSameBacklog(ProductBacklog backlog, Epic epic) {
        if (backlog == null || epic.getProductBacklog() == null
                || !backlog.getId().equals(epic.getProductBacklog().getId())) {
            throw new IllegalArgumentException("Epic does not belong to the same ProductBacklog as the UserStory");
        }
    }

    private void validateSprintAssignment(ProductBacklog backlog, SprintBacklog sprint) {
        if (sprint.getStatus() == SprintStatus.CLOSED) {
            throw new IllegalStateException("Cannot assign a UserStory to a closed Sprint");
        }
        if (backlog == null || backlog.getProject() == null || sprint.getProject() == null
                || !backlog.getProject().getId().equals(sprint.getProject().getId())) {
            throw new IllegalArgumentException("SprintBacklog does not belong to the same Project as the UserStory");
        }
    }
}
