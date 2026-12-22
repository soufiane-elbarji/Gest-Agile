package ma.ensa.gestagile.dao;

import ma.ensa.gestagile.entity.ProjectMember;
import ma.ensa.gestagile.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    boolean existsByProjectIdAndUserId(Long projectId, Long userId);
    boolean existsByProjectIdAndUserIdAndRole(Long projectId, Long userId, Role role);
    boolean existsByProjectIdAndUserIdAndRoleIn(Long projectId, Long userId, Collection<Role> roles);

    Optional<ProjectMember> findByProjectIdAndUserId(Long projectId, Long userId);

    List<ProjectMember> findByProjectId(Long projectId);

    List<ProjectMember> findByProjectIdAndRole(Long projectId, Role role);

    List<ProjectMember> findByUserId(Long userId);
}
