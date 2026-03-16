package com.base.repository;

import com.base.model.Account;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long>, JpaSpecificationExecutor<Account> {
    Optional<Account> findFirstByUsername(String username);

    Optional<Account> findFirstByEmail(String email);

    Optional<Account> findByUsername(String username);

    Boolean existsByRoleId(Long roleId);

    Boolean existsByEmail(String email);
}
