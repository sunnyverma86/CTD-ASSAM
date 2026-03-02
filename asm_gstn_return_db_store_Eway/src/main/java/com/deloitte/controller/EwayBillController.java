package com.deloitte.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.deloitte.common.entity.EWayBillAuthBean;
import com.deloitte.service.impl.EWayBillAuthService;
import com.deloitte.service.impl.EwayBillApiService;

import lombok.extern.log4j.Log4j2;

@RestController
@RequestMapping("/EwayBill")
@Log4j2
public class EwayBillController {

	@Autowired
	private EWayBillAuthService eWayBillAuthService;

	@Autowired
	private EwayBillApiService eWayBillApiService;

	private ResponseEntity<String> scheduleWithLogging(String application, String apiName) {

		long startTime = System.currentTimeMillis();
		log.info("🚀 [START] API={} | Application={}", apiName, application);

		try {
			// Step 1: Schedule Download
			log.info("📥 [STEP-1] Starting schedule download | Application={}", application);
			String response = eWayBillApiService.scheduleEwayBillDownload(application);
			log.info("✅ [STEP-1] Schedule download completed | Response={}", response);

			long timeTaken = System.currentTimeMillis() - startTime;
			log.info("🏁 [END] API={} | Application={} | TotalTimeTaken={} ms", apiName, application, timeTaken);

			return ResponseEntity.ok(response);

		} catch (Exception ex) {
			long timeTaken = System.currentTimeMillis() - startTime;

			log.error("❌ [ERROR] API={} | Application={} | TimeTaken={} ms | Message={}", apiName, application,
					timeTaken, ex.getMessage(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to process request for application=" + application);
		}
	}

	// =========================== AUTHENTICATION APIs
	// ==========http://10.79.1.225:8063/EwayBill/authenticate
	@GetMapping("/authenticate")
	public ResponseEntity<EWayBillAuthBean> authenticate() throws Exception {
		log.info("▶️ [START] authenticate");
		EWayBillAuthBean response = eWayBillAuthService.authenticateAndProcess();
		log.info("🏁 [END] authenticate");
		return ResponseEntity.ok(response);
	}

	@GetMapping("/eway-bill-download")
	public ResponseEntity<String> EwayBillDownload(@RequestParam String category) {
		return scheduleWithLogging(category, "EwayBillDownload");
	}

	// ========================= DOWNLOAD APIs

}
