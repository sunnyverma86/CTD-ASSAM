package com.deloitte.eway.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deloitte.common.entity.asm.EwayFileCountResponse;

@Repository
public interface EwayFileCountResponseRepository extends JpaRepository<EwayFileCountResponse, Long> {
}
