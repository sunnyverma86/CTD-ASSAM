package com.deloitte.eway.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deloitte.common.entity.asm.EwayFileDetailResponse;

@Repository
public interface EwayFileDetailResponseRepository extends JpaRepository<EwayFileDetailResponse, Long> {
}
