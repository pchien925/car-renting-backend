package com.base.repository;

import com.base.model.AdministrativeArea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdministrativeAreaRepository extends JpaRepository<AdministrativeArea, Long>, JpaSpecificationExecutor<AdministrativeArea> {
    Optional<AdministrativeArea> findFirstByPostalCode(String postalCode);
    boolean existsByParentId(Long parentId);

    Optional<AdministrativeArea> findFirstByNameAndKindAndParentId(String name, Integer kind, Long parentId);

    Optional<AdministrativeArea> findFirstByNameAndKindAndParentIdIsNull(String name, Integer kind);
}
