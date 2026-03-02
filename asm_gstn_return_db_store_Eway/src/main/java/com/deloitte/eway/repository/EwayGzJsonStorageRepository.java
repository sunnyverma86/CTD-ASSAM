package com.deloitte.eway.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deloitte.common.entity.asm.EwayGzJsonStorage;

@Repository
public interface EwayGzJsonStorageRepository extends JpaRepository<EwayGzJsonStorage, Long> {
}
