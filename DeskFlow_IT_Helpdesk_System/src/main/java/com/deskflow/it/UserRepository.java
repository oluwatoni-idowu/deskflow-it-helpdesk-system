package com.deskflow.it;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
public interface UserRepository extends JpaRepository<AppUser,Long> {
 Optional<AppUser> findByEmailIgnoreCase(String email);
 List<AppUser> findByRoleOrderByFullNameAsc(Role role);
 long countByRole(Role role);
}
