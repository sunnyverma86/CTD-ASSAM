package com.deloitte.eway.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deloitte.common.entity.EwbCountData;

@Repository
public interface EwbCountDataRepository extends JpaRepository<EwbCountData, Long> {

}
