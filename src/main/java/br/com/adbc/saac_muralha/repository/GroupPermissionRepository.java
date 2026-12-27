package br.com.adbc.saac_muralha.repository;

import br.com.adbc.saac_muralha.model.GroupPermission;
import br.com.adbc.saac_muralha.model.GroupPermissionId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupPermissionRepository extends JpaRepository<GroupPermission, GroupPermissionId> {
    List<GroupPermission> findByIdGroupId(Integer groupId);
    List<GroupPermission> findByIdPermissionId(Integer permissionId);
}
