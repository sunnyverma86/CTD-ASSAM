package com.deloitte.service.support;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.deloitte.common.bean.DateHepler;
import com.deloitte.common.entity.CommonDateData;
import com.deloitte.common.entity.DateCountData;
import com.deloitte.repository.CommonDateDataRepository;
import com.deloitte.repository.DateCountDataRepository;
import com.deloitte.service.impl.CommonServiceGstrImpl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
public class CommonServiceGstrUtilityImpl {

	@Autowired
	private CommonServiceGstrImpl CommonServiceGstrImpl;

	@Autowired
	private CommonDateDataRepository commonDateDataRepository;

	@Autowired
	private DateCountDataRepository dateCountDataRepository;

	@Autowired
	private FileDownloadHelperCommon fileDownloadHelperCommon;

	@PersistenceContext
	private EntityManager entityManager;

	@Value("${start.date.values}")
	private String startDateValues;

	// 1
	public String scheduleDownload(String application) {

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		String username = "GSTG2G18";

		LocalDate endDateLocal = LocalDate.now().minusDays(1);
		String endDate = endDateLocal.format(formatter);
		String startDate = startDateValues;

		log.info("Schedule download started | Application={} | Username={} | StartDate={} | EndDate={}", application,
				username, startDate, endDate);

		long startTime = System.currentTimeMillis();

		try {
			String response = getForDateRange(username, startDate, endDate, application);// 1 Method

			long timeTaken = System.currentTimeMillis() - startTime;

			log.info("Schedule download completed successfully | Application={} | TimeTaken={} ms", application,
					timeTaken);

			return response + "  StartDate:" + startDate + "  EndDate:" + endDate;

		} catch (Exception ex) {
			long timeTaken = System.currentTimeMillis() - startTime;

			log.error("Schedule download failed | Application={} | TimeTaken={} ms | Error={}", application, timeTaken,
					ex.getMessage(), ex);

			throw ex;
		}
	}

	// 1:1
	private String getForDateRange(String username, String startDate, String endDate, String application) {

		log.info("▶️ [START] getForDateRange | User={} | Application={} | StartDate={} | EndDate={}", username,
				application, startDate, endDate);

		long startTime = System.currentTimeMillis();

		// Step 4: Validate input parameters
		if (StringUtils.isAnyBlank(username, startDate, endDate, application)) {
			log.warn("❌ Invalid parameters | User={} | StartDate={} | EndDate={} | Application={}", username, startDate,
					endDate, application);
			return "Username or Dates or Application cannot be empty";
		}

		// Step 5: Generate date list
		List<String> dateList = DateHepler.getDateRange(startDate, endDate);// 1:1:1

		if (CollectionUtils.isEmpty(dateList)) {
			log.warn("❌ Date list empty | StartDate={} | EndDate={}", startDate, endDate);
			return "Date list cannot be null";
		}

		log.info("📆 Total dates to process: {}", dateList.size());

		// Step 6: Start GST processing
		getGstrData(username, dateList, application);// 1:1:2

		long totalTime = System.currentTimeMillis() - startTime;

		log.info("🏁 [END] getForDateRange1 completed | Application={} | TimeTaken={} ms", application, totalTime);

		return application + ": Details has been saved for date between " + startDate + " and " + endDate;
	}

	// 1:1:2
	private void getGstrData(String username, List<String> dateList, String application) {

		if (!dateList.isEmpty()) {

			log.info("▶ Starting GSTR data population | User={} | Application={} | TotalDates={}", username,
					application, dateList.size());

			dateList.forEach(date -> {

				log.info("➡ Processing date: {} | User={} | Application={}", date, username, application);

				String response = processDateForGstr(username, date, application);// 1:1:2:1

				log.info("✔ {} Population response | Date={} | Response={}", application, date, response);

			});

			log.info("✅ Completed GSTR data population | User={} | Application={}", username, application);
		} else {
			log.warn("⚠ Date list is empty | User={} | Application={}", username, application);
		}
	}

	// 1:1:2:1
	private String processDateForGstr(String username, String date, String application) {
		log.info("Step 1: Start processing for Application: {}, Date: {}, User: {}", application, date, username);
		CommonDateData existingDate = commonDateDataRepository.findByDateAndApplication(date, application);
		String response = null;
		if (existingDate != null) {
			System.out.println("application: " + application + " Date: " + date
					+ " is already in the database.  process:" + existingDate.getIsProcessed());
			if (existingDate.getIsProcessed().equals(false)) {
				response = beforeGetFromGstn(username, date, application);// 1:1:2:1:1
			}
			return response;
		}
		CommonDateData objCommonDateData = new CommonDateData();
		objCommonDateData.setIsProcessed(false);
		objCommonDateData.setDate(date);
		objCommonDateData.setApplication(application);

		try {
			commonDateDataRepository.save(objCommonDateData);

			response = beforeGetFromGstn(username, date, application);// 1:1:2:1:1
			System.out.println("Processed date: " + date + " Application:" + application);
		} catch (Exception e) {
			System.err.println(
					"Failed to process date: " + date + " Application:" + application + ". Error: " + e.getMessage());
		}
		return response;
	}

	// 1:1:2:1:1
	private String beforeGetFromGstn(String username, String date, String application) {

		String info = "FutureAttributes";
		String responseBody;

		if (application.equalsIgnoreCase("recon")) {
			responseBody = CommonServiceGstrImpl.getReconFromGstn(username, date);// 1:1:2:1:1:1
		} else {

			responseBody = CommonServiceGstrImpl.getCommonGstrAndOtherDownloadAsm(username, date, application, info);// 1:1:2:1:1:2
		}

		log.info("GSTN Response | Date={} | Application={} | Response={}", date, application, responseBody);

		if (responseBody.contains("Files has been saved successfully")) {

			// 🔹 Check if ANY FAIL exists for same date & application
			List<DateCountData> failList = dateCountDataRepository.findByDateAndApplicationAndIsProcessed(date,
					application, "Fail");

			if (failList.isEmpty()) {

				CommonDateData objCommonDateData = commonDateDataRepository.findByDateAndApplication(date, application);

				objCommonDateData.setIsProcessed(true);
				commonDateDataRepository.save(objCommonDateData);

				log.info("✅ Marked Processed = TRUE | Date={} | Application={}", date, application);

			} else {
				log.warn("⚠ FAIL record exists, NOT marking TRUE | Date={} | Application={} | FailCount={}", date,
						application, failList.size());
			}
		}

		return responseBody;
	}

	public long saveDataFromJsonToDb(String application) {
		return fileDownloadHelperCommon.saveDataFromJsonToDb(application);
	}

}
