package br.com.adbc.saac_muralha.repository;

import br.com.adbc.saac_muralha.model.EntityUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<EntityUser, Long> {

    boolean existsByEmailAndDeletedAtIsNull(String email);

    Optional<EntityUser> findByEmailAndDeletedAtIsNull(String email);

    List<EntityUser> findAllByDeletedAtIsNull();

    // --- NOVO: paginação respeitando soft delete (uso GLOBAL) ---
    Page<EntityUser> findAllByDeletedAtIsNull(Pageable pageable);

    // --- NOVO: paginação filtrada por unidade (uso LOCAL) ---
    Page<EntityUser> findAllByDeletedAtIsNullAndUnityId(Long unityId, Pageable pageable);

    // --- NOVO: busca por id apenas entre os deletados (necessário para restore) ---
    @Query("SELECT u FROM EntityUser u WHERE u.userId = :id AND u.deletedAt IS NOT NULL")
    Optional<EntityUser> findDeletedById(@Param("id") Long id);

    @Modifying
    @Query("UPDATE EntityUser u SET u.failedLoginAttempts = u.failedLoginAttempts + 1 " +
            "WHERE u.email = :email AND u.deletedAt IS NULL")
    void incrementFailedAttempts(@Param("email") String email);

    @Modifying
    @Query("UPDATE EntityUser u SET u.lockedUntil = :until, u.failedLoginAttempts = 0 " +
            "WHERE u.email = :email AND u.failedLoginAttempts >= :max")
    void lockIfExceeded(@Param("email") String email, @Param("max") int max,
                        @Param("until") LocalDateTime until);

    @Modifying
    @Query("UPDATE EntityUser u SET u.failedLoginAttempts = 0, u.lockedUntil = null " +
            "WHERE u.email = :email")
    void resetFailedAttempts(@Param("email") String email);




}
