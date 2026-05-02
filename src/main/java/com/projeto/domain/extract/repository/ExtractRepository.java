package com.projeto.domain.extract.repository;

import com.projeto.domain.extract.entity.Extract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExtractRepository extends JpaRepository<Extract, Long> {

    Optional<Extract> findByName (String name);
    Page findByUserId(Long userId, Pageable pageable);
    Optional<Extract> findByIdAndUserId(Long id, Long userId);
    boolean existsByIdAndUserId(Long id, Long userId);
    @Query("""
        SELECT COUNT(e.id)
        FROM Extract e
        WHERE e.id IN :ids
          AND e.user.id = :userId
    """)
    long countOwnedByUser(@Param("ids") List<Long> ids,
                          @Param("userId") Long userId);

    Optional<Extract> findByUserId(Long userId);

    boolean existsByName(String name);

}
