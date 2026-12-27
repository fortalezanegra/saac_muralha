package br.com.adbc.saac_muralha.repository;

import br.com.adbc.saac_muralha.model.EntityUser;
import br.com.adbc.saac_muralha.repository.projection.EffectivePermissionProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserPermissionRepository extends JpaRepository<EntityUser, Long> {

    @Query(value = """
        WITH RECURSIVE GroupHierarchy AS (
            -- Grupos do usuário: definem o escopo
            SELECT ug.groupId AS group_id, eg.scopeType AS scope
            FROM UserGroup ug
            INNER JOIN EntityGroup eg ON eg.groupId = ug.groupId
            WHERE ug.userId = :userId

            UNION

            -- Subgrupos: mantêm o escopo do grupo de origem
            SELECT gs.childGroupId, gh.scope
            FROM GroupSubgroup gs
            INNER JOIN GroupHierarchy gh ON gs.parentGroupId = gh.group_id
        )
        SELECT
            p.code AS code,
            CASE
                WHEN MAX(CASE WHEN gh.scope = 'GLOBAL' THEN 1 ELSE 0 END) = 1
                THEN 'GLOBAL'
                ELSE 'LOCAL'
            END AS scope
        FROM GroupHierarchy gh
        INNER JOIN GroupPermission gp ON gp.groupId = gh.group_id
        INNER JOIN Permission p ON p.permissionId = gp.permissionId
        GROUP BY p.code
        """, nativeQuery = true)
    List<EffectivePermissionProjection> findEffectivePermissions(@Param("userId") Long userId);
}
