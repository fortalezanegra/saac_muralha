package br.com.adbc.saac_muralha.repository;

import br.com.adbc.saac_muralha.model.UserGroup;
import br.com.adbc.saac_muralha.model.UserGroupId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserGroupRepository extends JpaRepository<UserGroup, UserGroupId> {
    List<UserGroup> findByIdUserId(Long userId);
}
