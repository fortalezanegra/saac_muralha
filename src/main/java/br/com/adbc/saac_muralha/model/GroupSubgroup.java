package br.com.adbc.saac_muralha.model;

import br.com.adbc.saac_muralha.model.GroupSubgroupId;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "GroupSubgroup")
public class GroupSubgroup {

    @EmbeddedId
    private GroupSubgroupId id;

    @Column(name = "createdAt", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    public GroupSubgroup() {}

    public GroupSubgroup(Integer parentGroupId, Integer childGroupId) {
        this.id = new GroupSubgroupId(parentGroupId, childGroupId);
    }

    public GroupSubgroupId getId() { return id; }

    public Integer getParentGroupId() { return id.getParentGroupId(); }
    public Integer getChildGroupId() { return id.getChildGroupId(); }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
