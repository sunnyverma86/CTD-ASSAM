package com.deloitte.returns.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deloitte.returns.entity.ReturnFileCountResponse;

@Repository
public interface ReturnFileCountResponseRepository extends JpaRepository<ReturnFileCountResponse, Long> {

}
