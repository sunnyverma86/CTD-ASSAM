package com.deloitte.eway.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.deloitte.common.entity.DateInfoEwayBill;

public interface DateInfoEwayBillRepository extends JpaRepository<DateInfoEwayBill, Long> {

	DateInfoEwayBill findDateDataByDateAndCategory(String date, String category);

	DateInfoEwayBill findByDateAndCategory(String date, String category);

}
