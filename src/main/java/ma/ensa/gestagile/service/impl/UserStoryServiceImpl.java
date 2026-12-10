package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.EpicRepository;
import ma.ensa.gestagile.dao.ProductBacklogRepository;
import ma.ensa.gestagile.dao.SprintBacklogRepository;
import ma.ensa.gestagile.dao.UserStoryRepository;
import ma.ensa.gestagile.entity.Epic;
import ma.ensa.gestagile.entity.ProductBacklog;
import ma.ensa.gestagile.entity.SprintBacklog;
import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.SprintStatus;
import ma.ensa.gestagile.enums.Status;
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

    public UserStoryServiceImpl(
            UserStoryRepository userStoryRepository,
            ProductBacklogRepository productBacklogRepository,
            EpicRepository epicRepository,
            SprintBacklogRepository sprintBacklogRepository,
            EpicService epicService) {
        this.userStoryRepository = userStoryRepository;
        this.productBacklogRepository = productBacklogRepository;
        this.epicRepository = epicRepository;
        this.sprintBacklogRepository = sprintBacklogRepository;
        this.epicService = epicService;
    }

    @Override
    public UserStory createUserStory(Long productBacklogId, UserStory userStory) {
        if (userStory == null || userStory.getTitle() == null || userStory.getTitle().isBlank()) {
            throw new IllegalArgumentException("UserStory title cannot be empty");
        }

        ProductBacklog backlog = productBacklogRepository.findById(productBacklogId)
                .orElseThrow(() -> new EntityNotFoundException("ProductBacklog not found with id: " + productBacklogId));

        userStory.setProductBacklog(backlog);

        if (userStory.getStatus() == null) {
            userStory.setStatus(Status.TO_DO);
        }
        if (userStory.getPriority() == null) {
            userStory.setPriority(Priority.SHOULD_HAVE);
        }

        if (userStory.getEpic() != null && userStory.getEpic().getId() != null) {
            Epic epic = getEpicOrThrow(userStory.getEpic().getId());
            validateSameBacklog(backlog, epic);
            userStory.setEpic(epic);
        } else {
            userStory.setEpic(epicService.getOrCreateDefaultEpic(backlog));
        }

        if (userStory.getSprintBacklog() != null && userStory.getSprintBacklog().getId() != null) {
            SprintBacklog sprint = getSprintOrThrow(userStory.getSprintBacklog().getId());
            validateSprintAssignment(backlog, sprint);
            userStory.setSprintBacklog(sprint);
        } else {
            userStory.setSprintBacklog(null);
        }

        return userStoryRepository.save(userStory);
    }

    @Override
    public UserStory updateUserStory(Long id, UserStory userStory) {
        UserStory existing = getUserStoryOrThrow(id);

        if (userStory.getTitle() != null && !userStory.getTitle().isBlank()) {
            existing.setTitle(userStory.getTitle());
        }
        existing.setDescription(userStory.getDescription());

        if (userStory.getPriority() != null) {
            existing.setPriority(userStory.getPriority());
        }
        if (userStory.getStatus() != null) {
            existing.setStatus(userStory.getStatus());
        }

        return userStoryRepository.save(existing);
    }

    @Override
    public boolean deleteUserStory(Long id) {
        if (!userStoryRepository.existsById(id)) {
            return false;
        }
        userStoryRepository.deleteById(id);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStory> findAllUserStories() {
        return userStoryRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserStory> findUserStoryById(Long id) {
        return userStoryRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStory> findUserStoriesByProductBacklog(Long productBacklogId) {
        if (!productBacklogRepository.existsById(productBacklogId)) {
            throw new EntityNotFoundException("ProductBacklog not found with id: " + productBacklogId);
        }
        return userStoryRepository.findByProductBacklogId(productBacklogId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStory> findUserStoriesByEpic(Long epicId) {
        if (!epicRepository.existsById(epicId)) {
            throw new EntityNotFoundException("Epic not found with id: " + epicId);
        }
        return userStoryRepository.findByEpicId(epicId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserStory> findUserStoriesBySprintBacklog(Long sprintBacklogId) {
        if (!sprintBacklogRepository.existsById(sprintBacklogId)) {
            throw new EntityNotFoundException("SprintBacklog not found with id: " + sprintBacklogId);
        }
        return userStoryRepository.findBySprintBacklogId(sprintBacklogId);
    }

    @Override
    public UserStory updateStatus(Long id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        UserStory story = getUserStoryOrThrow(id);
        story.setStatus(status);
        return userStoryRepository.save(story);
    }

    @Override
    public UserStory updatePriority(Long id, Priority priority) {
        if (priority == null) {
            throw new IllegalArgumentException("Priority cannot be null");
        }
        UserStory story = getUserStoryOrThrow(id);
        story.setPriority(priority);
        return userStoryRepository.save(story);
    }

    @Override
    public UserStory assignToEpic(Long userStoryId, Long epicId) {
        UserStory story = getUserStoryOrThrow(userStoryId);
        Epic epic = getEpicOrThrow(epicId);

        validateSameBacklog(story.getProductBacklog(), epic);
        story.setEpic(epic);
        return userStoryRepository.save(story);
    }

    @Override
    public UserStory assignToSprint(Long userStoryId, Long sprintBacklogId) {
        UserStory story = getUserStoryOrThrow(userStoryId);
        SprintBacklog sprint = getSprintOrThrow(sprintBacklogId);

        validateSprintAssignment(story.getProductBacklog(), sprint);
        story.setSprintBacklog(sprint);

        if (story.getTasks() != null) {
            story.getTasks().forEach(task -> task.setSprintBacklog(sprint));
        }

        return userStoryRepository.save(story);
    }

    @Override
    public UserStory removeFromSprint(Long userStoryId) {
        UserStory story = getUserStoryOrThrow(userStoryId);

        if (story.getSprintBacklog() != null && story.getSprintBacklog().getStatus() == SprintStatus.CLOSED) {
            throw new IllegalStateException("Cannot remove a UserStory from a closed Sprint");
        }

        story.setSprintBacklog(null);
        if (story.getTasks() != null) {
            story.getTasks().forEach(task -> task.setSprintBacklog(null));
        }

        return userStoryRepository.save(story);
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
