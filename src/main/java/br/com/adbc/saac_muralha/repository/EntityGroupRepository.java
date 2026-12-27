package br.com.adbc.saac_muralha.repository;

import br.com.adbc.saac_muralha.model.EntityGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EntityGroupRepository extends JpaRepository<EntityGroup, Integer> {
    Optional<EntityGroup> findByName(String name);
}
