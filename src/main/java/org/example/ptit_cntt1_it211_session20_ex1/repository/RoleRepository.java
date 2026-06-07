package org.example.ptit_cntt1_it211_session20_ex1.repository;

import org.example.ptit_cntt1_it211_session20_ex1.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}
