package com.deloitte.eway.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deloitte.common.entity.EWayBillAuthBean;

@Repository
public interface EWayBillBeanRepository extends JpaRepository<EWayBillAuthBean, Long> {

	EWayBillAuthBean findFirstByOrderByIdDesc();

}
