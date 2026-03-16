package com.base.repository;

import com.base.model.Setting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SettingRepository extends JpaRepository<Setting, Long>, JpaSpecificationExecutor<Setting> {
    Optional<Setting> findFirstByGroupNameAndKeyName(String groupName, String keyName);
    Optional<Setting> findFirstByKeyName(String keyName);
}