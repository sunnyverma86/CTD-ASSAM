package com.deloitte.controller;

import java.util.function.Supplier;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.deloitte.service.support.CommonServiceGstrUtilityImpl;

import lombok.extern.log4j.Log4j2;

@RestController
@RequestMapping("/common/gstr")
@Log4j2
public class ReturnController {

	@Autowired
	private CommonServiceGstrUtilityImpl commonControllerGstrUtilityImpl;

	private ResponseEntity<String> scheduleWithLogging(String application, String apiName) {

		long startTime = System.currentTimeMillis();
		log.info("🚀 [START] API={} | Application={}", apiName, application);

		try {
			// Step 1: Schedule Download
			log.info("📥 [STEP-1] Starting schedule download | Application={}", application);
			String response = commonControllerGstrUtilityImpl.scheduleDownload(application);
			log.info("✅ [STEP-1] Schedule download completed | Response={}", response);

			return ResponseEntity.ok(response);

		} catch (Exception ex) {
			long timeTaken = System.currentTimeMillis() - startTime;

			log.error("❌ [ERROR] API={} | Application={} | TimeTaken={} ms | Message={}", apiName, application,
					timeTaken, ex.getMessage(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Failed to process request for application=" + application);
		}
	}

	// ========================== 1️⃣ DOWNLOAD APIs ==========================
	@GetMapping("/scheduleCmp08")
	public ResponseEntity<String> scheduleCmp08Download() {
		return scheduleWithLogging("cmp08", "scheduleCmp08Download");

	}

	@GetMapping("/schedule-recon-data-download")
	public ResponseEntity<String> scheduleReconDataDownload() {
		return scheduleWithLogging("recon", "scheduleReconDataDownload");
	}

	@GetMapping("/scheduleGstr1")
	public ResponseEntity<String> scheduleGstr1Download() {
		return scheduleWithLogging("gstr1", "scheduleGstr1Download");
	}

	@GetMapping("/scheduleGstr3b")
	public ResponseEntity<String> scheduleGstr3bDownload() {
		return scheduleWithLogging("gstr3b", "scheduleGstr3bDownload");
	}

	@GetMapping("/scheduleGstr7")
	public ResponseEntity<String> scheduleGstr7Download() {
		return scheduleWithLogging("gstr7", "scheduleGstr7Download");
	}

	@GetMapping("/schedulePayment")
	public ResponseEntity<String> schedulePaymentDownload() {
		return scheduleWithLogging("payment", "schedulePaymentDownload");
	}

	@GetMapping("/scheduleGstr1a")
	public ResponseEntity<String> scheduleGstr1aDownload() {
		return scheduleWithLogging("gstr1a", "scheduleGstr1aDownload");
	}

	@GetMapping("/scheduleGstr98a")
	public ResponseEntity<String> scheduleGstr98aDownload() {
		return scheduleWithLogging("gstr98a", "scheduleGstr98aDownload");
	}

	@GetMapping("/scheduleGstr9c")
	public ResponseEntity<String> scheduleGstr9cDownload() {
		return scheduleWithLogging("gstr9c", "scheduleGstr9cDownload");
	}

	@GetMapping("/scheduleGstr9")
	public ResponseEntity<String> scheduleGstr9Download() {
		return scheduleWithLogging("gstr9", "scheduleGstr9Download");
	}

	@GetMapping("/scheduleGstr10")
	public ResponseEntity<String> scheduleGstr10Download() {
		return scheduleWithLogging("gstr10", "scheduleGstr10Download");
	}

	@GetMapping("/scheduleItc02")
	public ResponseEntity<String> scheduleItc02Download() {
		return scheduleWithLogging("itc02", "scheduleItc02Download");
	}

	@GetMapping("/scheduleGstr8")
	public ResponseEntity<String> scheduleGstr8Download() {
		return scheduleWithLogging("gstr8", "scheduleGstr8Download");
	}

	@GetMapping("/scheduleGstr2b")
	public ResponseEntity<String> scheduleGstr2bDownload() {
		return scheduleWithLogging("gstr2b", "scheduleGstr2bDownload");
	}

	@GetMapping("/scheduleGstr3")
	public ResponseEntity<String> scheduleGstr3Download() {
		return scheduleWithLogging("gstr3", "scheduleGstr3Download");
	}

	@GetMapping("/scheduleGstr11")
	public ResponseEntity<String> scheduleGstr11Download() {
		return scheduleWithLogging("gstr11", "scheduleGstr11Download");
	}

	@GetMapping("/scheduleGstr4")
	public ResponseEntity<String> scheduleGstr4Download() {
		return scheduleWithLogging("gstr4", "scheduleGstr4Download");
	}

	@GetMapping("/scheduleGstr9a")
	public ResponseEntity<String> scheduleGstr9aDownload() {
		return scheduleWithLogging("gstr9a", "scheduleGstr9aDownload");
	}

	@GetMapping("/scheduleGstr5")
	public ResponseEntity<String> scheduleGstr5Download() {
		return scheduleWithLogging("gstr5", "scheduleGstr5Download");
	}

	@GetMapping("/schedulePmt")
	public ResponseEntity<String> schedulePmtDownload() {
		return scheduleWithLogging("pmt", "schedulePmtDownload");
	}

	@GetMapping("/scheduleGstr1r3b")
	public ResponseEntity<String> scheduleGstr1r3bDownload() {
		return scheduleWithLogging("gstr1r3b", "scheduleGstr1r3bDownload");
	}

	@GetMapping("/scheduleGstr12")
	public ResponseEntity<String> scheduleGstr12Download() {
		return scheduleWithLogging("gstr12", "scheduleGstr12Download");
	}

	@GetMapping("/scheduleGstr13")
	public ResponseEntity<String> scheduleGstr13Download() {
		return scheduleWithLogging("gstr13", "scheduleGstr13Download");
	}

	@GetMapping("/scheduleGstr14")
	public ResponseEntity<String> scheduleGstr14Download() {
		return scheduleWithLogging("gstr14", "scheduleGstr14Download");
	}
	
	@GetMapping("/saveDataIntoToDb") // working-checked
	public ResponseEntity<String> saveDataFromJson(@RequestParam String application) {

		return executeWithLogging("saveDataFromJson", application,
				() -> String.valueOf(commonControllerGstrUtilityImpl.saveDataFromJsonToDb(application)));
	}
	
	private ResponseEntity<String> executeWithLogging(String apiName, String application, Supplier<String> supplier) {

		log.info("▶️ [START] {} | Application={}", apiName, application);
		long startTime = System.currentTimeMillis();

		try {
			String response = supplier.get();
			long timeTaken = System.currentTimeMillis() - startTime;

			log.info("🏁 [END] {} | Application={} | Response={} | TimeTaken={} ms", apiName, application, response,
					timeTaken);

			return ResponseEntity.ok(response);

		} catch (Exception ex) {
			log.error("❌ [ERROR] {} | Application={}", apiName, application, ex);
			return ResponseEntity.internalServerError().body("Internal Server Error while executing " + apiName);
		}
	}

}
