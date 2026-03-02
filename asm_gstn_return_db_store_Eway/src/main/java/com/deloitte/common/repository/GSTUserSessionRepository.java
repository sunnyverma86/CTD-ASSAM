package com.deloitte.common.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deloitte.returns.entity.GSTUserSession;

@Repository
public interface GSTUserSessionRepository extends JpaRepository<GSTUserSession, Long> {

	List<GSTUserSession> findByUserNameOrderByCreateDateTimeDesc(String username);

}
