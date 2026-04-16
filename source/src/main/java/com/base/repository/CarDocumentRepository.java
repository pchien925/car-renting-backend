package com.base.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import com.base.model.CarDocument;

@Repository
public interface CarDocumentRepository extends JpaRepository<CarDocument, Long>, JpaSpecificationExecutor<CarDocument> {

}

