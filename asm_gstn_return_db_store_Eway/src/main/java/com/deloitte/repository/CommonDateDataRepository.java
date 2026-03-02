package com.deloitte.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.deloitte.common.entity.CommonDateData;

public interface CommonDateDataRepository extends JpaRepository<CommonDateData, Long> {

	CommonDateData findByDateAndApplication(String date, String application);

}
