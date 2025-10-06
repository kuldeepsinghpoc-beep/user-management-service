package com.userservice.repository;

import com.userservice.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);

    boolean existsByName(String name);

    @Query("SELECT r FROM Role r WHERE r.isActive = true")
    Set<Role> findAllActiveRoles();

    @Query("SELECT r FROM Role r WHERE r.name IN :roleNames AND r.isActive = true")
    Set<Role> findByNameInAndIsActive(Set<String> roleNames);
}