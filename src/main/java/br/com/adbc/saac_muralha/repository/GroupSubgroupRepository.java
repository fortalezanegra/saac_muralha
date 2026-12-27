package br.com.adbc.saac_muralha.repository;

import br.com.adbc.saac_muralha.model.GroupSubgroup;
import br.com.adbc.saac_muralha.model.GroupSubgroupId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupSubgroupRepository extends JpaRepository<GroupSubgroup, GroupSubgroupId> {
    List<GroupSubgroup> findByIdParentGroupId(Integer parentGroupId);
    List<GroupSubgroup> findByIdChildGroupId(Integer childGroupId);
}
