package com.deloitte.returns.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deloitte.returns.entity.ReturnFileDetailResponse;

@Repository
public interface ReturnDetailResponseRepository extends JpaRepository<ReturnFileDetailResponse, Long> {

}
