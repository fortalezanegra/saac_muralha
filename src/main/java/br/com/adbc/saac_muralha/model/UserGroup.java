package br.com.adbc.saac_muralha.model;

import br.com.adbc.saac_muralha.model.UserGroupId;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "UserGroup")
public class UserGroup {

    @EmbeddedId
    private UserGroupId id;

    @Column(name = "createdAt", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    public UserGroup() {}

    public UserGroup(Long userId, Integer groupId) {
        this.id = new UserGroupId(userId, groupId);
    }

    public UserGroupId getId() { return id; }

    public Long getUserId() { return id.getUserId(); }
    public Integer getGroupId() { return id.getGroupId(); }

    public LocalDateTime getCreatedAt() { return createdAt; }
}
