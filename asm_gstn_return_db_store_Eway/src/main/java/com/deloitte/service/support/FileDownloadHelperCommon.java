package com.deloitte.service.support;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.zip.GZIPInputStream;

import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream;
import org.springframework.stereotype.Component;

import com.deloitte.common.bean.Result;
import com.deloitte.common.entity.DateReturnGzFilePath;
import com.deloitte.returns.entity.ReturnGzJsonStorage;
import com.deloitte.returns.entity.Cmp8.Cmp8;
import com.deloitte.returns.entity.Gstr1.Gstr1;
import com.deloitte.returns.entity.Gstr10.Gstr10;
import com.deloitte.returns.entity.Gstr11.Gstr11;
import com.deloitte.returns.entity.Gstr1A.Gstr1A;
import com.deloitte.returns.entity.Gstr2b.Gstr2b;
import com.deloitte.returns.entity.Gstr3b.Gstr3b;
import com.deloitte.returns.entity.Gstr4.Gstr4;
import com.deloitte.returns.entity.Gstr5.Gstr5;
import com.deloitte.returns.entity.Gstr7.Gstr7;
import com.deloitte.returns.entity.Gstr8.Gstr8;
import com.deloitte.returns.entity.Gstr9.Gstr9;
import com.deloitte.returns.entity.Gstr98a.Gstr98a;
import com.deloitte.returns.entity.Gstr9a.Gstr9A;
import com.deloitte.returns.entity.Gstr9c.Gstr9c;
import com.deloitte.returns.entity.Itc2.Itc2;
import com.deloitte.returns.entity.Payment.Payment;
import com.deloitte.service.abs.AbstractFileDownloadHelperCommon;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.log4j.Log4j2;

@Component
@Log4j2
public class FileDownloadHelperCommon extends AbstractFileDownloadHelperCommon {

	public Result downloadAndProcessFileWithOutSaveInDb(String fileUrl, String date, String fileNumValue,
			String application, Long returnFilecountId, Long returnFileDetailId) {

		long start = System.currentTimeMillis();

		log.info("▶ START | app={} | date={} | file={} | url={}", application, date, fileNumValue, fileUrl);

		try {

			// 1️⃣ Validate input
			if (fileUrl == null || fileUrl.isBlank()) {
				return new Result(null, "Invalid file URL.");
			}

			if (fileNumValue == null || fileNumValue.isBlank()) {
				return new Result(null, "Invalid file number.");
			}

			int fileNum;
			try {
				fileNum = Integer.parseInt(fileNumValue);
			} catch (NumberFormatException e) {
				return new Result(null, "File number must be numeric.");
			}

			// 2️⃣ Correct method call (Proper order)
			String message = downloadAndStoreGzFile(fileUrl, fileNum, application, date, returnFileDetailId,
					returnFilecountId);

			long time = System.currentTimeMillis() - start;

			if (message != null && message.toLowerCase().contains("success")) {

				log.info("✔ SUCCESS | app={} | date={} | file={} | time={}ms | msg={}", application, date, fileNumValue,
						time, message);

				return new Result("SUCCESS", message);

			} else {

				log.warn("⚠ PROCESS COMPLETED WITH MESSAGE | app={} | date={} | file={} | time={}ms | msg={}",
						application, date, fileNumValue, time, message);

				return new Result(null, message);
			}

		} catch (Exception ex) {

			long time = System.currentTimeMillis() - start;

			log.error("🔥 CRITICAL FAILURE | app={} | date={} | file={} | time={}ms", application, date, fileNumValue,
					time, ex);

			return new Result(null, "Error: " + ex.getMessage());
		}
	}

	private String downloadAndStoreGzFile(String fileUrl, int fileNum, String application, String date,
			Long returnFileDetailPrimaryId, Long returnFileCountPrimaryId) {

		if (fileUrl == null || fileUrl.isBlank()) {
			return "Invalid file URL.";
		}

		if (application == null || application.isBlank()) {
			return "Invalid application name.";
		}

		if (date == null || date.isBlank()) {
			return "Invalid date.";
		}

		try {

			// 1️⃣ Create base directory (Better: configure from application.properties)
			String baseDir = resolveDirectoryPath(application); // your existing method
			Path appPath = Paths.get(baseDir);
			Path dateFolder = appPath.resolve(date);
			Files.createDirectories(dateFolder);

			// 2️⃣ Create file name
			String fileName = date + "_" + fileNum + "_downloaded_file.gz";
			Path gzPath = dateFolder.resolve(fileName);

			log.info("📂 Target GZ Path: {}", gzPath.toAbsolutePath());

			// 3️⃣ If file already exists
			if (Files.exists(gzPath)) {
				log.info("⚠ File already exists: {}", gzPath.getFileName());
				return "File already downloaded.";
			}

			// 4️⃣ Download using stream (memory safe)
			downloadWithRetry(fileUrl, gzPath);

			log.info("✅ GZ File saved successfully at: {}", gzPath.toAbsolutePath());

			// 5️⃣ Extract and store JSON into DB
			extractAndStoreJson(gzPath.toFile(), fileNum, application, date, returnFileDetailPrimaryId,
					returnFileCountPrimaryId);

			return "File downloaded and processed successfully.";

		} catch (Exception e) {
			log.error("❌ Error while downloading file | URL={} | Reason={}", fileUrl, e.getMessage(), e);
			return "Error while processing file: " + e.getMessage();
		}
	}

	// ========================= DIRECTORY RESOLVER =========================
	protected String resolveDirectoryPath(String application) {

		// log.info("▶ Resolving directory path for application: {}", application);

		if (application == null || application.trim().isEmpty()) {
			// log.warn("⚠ Application is null or empty. Using default CMP08 directory
			// path.");
			return cmp8FileLocation;
		}

		switch (application.toLowerCase()) {

		case "gstr1":
			return gstr1FileLocation;

		case "gstr1a":
			return gstr1AFileLocation;

		case "gstr3b":
			return gstr3bFileLocation;

		case "gstr4":
			return gstr4FileLocation;

		case "gstr5":
			return gstr5FileLocation;

		case "gstr7":
			return gstr7FileLocation;

		case "gstr8":
			return gstr8FileLocation;

		case "gstr9":
			return gstr9FileLocation;

		case "gstr9c":
			return gstr9cFileLocation;

		case "gstr9a":
			return gstr9aFileLocation;

		case "gstr10":
			return gstr10FileLocation;

		case "gstr11":
			return gstr11FileLocation;

		case "gstr2b":
			return gstr2bFileLocation;

		case "cmp08":
			return cmp8FileLocation;

		case "itc02":
			return itc2FileLocation;

		case "payment":
			return paymentFileLocation;

		case "ewaybill":
			return ewayBillFileLocation;

		case "ewaybill-extracted":
			return ewayBillExtractedFileLocation;

		default:
			// log.warn("⚠ Unknown application: {} | using default CMP08 path",
			// application);
			return cmp8FileLocation;
		}
	}

	private void downloadWithRetry(String url, Path targetPath) throws IOException {

		int attempt = 1;

		while (attempt <= HARD_MAX_RETRY) {

			try (InputStream in = new BufferedInputStream(new URL(url).openStream())) {

				Files.copy(in, targetPath, StandardCopyOption.REPLACE_EXISTING);
				log.info("✔ Downloaded: {}", targetPath.getFileName());
				return;

			} catch (IOException ex) {

				if (attempt == HARD_MAX_RETRY) {
					throw ex;
				}

				log.warn("⚠ Attempt {}/{} failed. Retrying... | Reason={}", attempt, HARD_MAX_RETRY, ex.getMessage());

				try {
					Thread.sleep(3000);
				} catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				attempt++;
			}
		}
	}

	private void extractAndStoreJson(File gzFile, int fileNum, String application, String date,
			Long returnFileDetailPrimaryId, Long returnFileCountPrimaryId) throws Exception {

		long start = System.currentTimeMillis();
		log.info("▶ START TAR.GZ Extraction | file={}", gzFile.getAbsolutePath());

		ObjectMapper objectMapper = new ObjectMapper();
		List<ReturnGzJsonStorage> batchList = new ArrayList<>();
		int sequenceNumber = 1;
		int successCount = 0;

		try (GZIPInputStream gzipInputStream = new GZIPInputStream(new FileInputStream(gzFile));
				TarArchiveInputStream tarInput = new TarArchiveInputStream(gzipInputStream)) {

			TarArchiveEntry entry;

			while ((entry = tarInput.getNextTarEntry()) != null) {

				if (entry.isDirectory()) {
					continue;
				}

				log.info("📄 Processing TAR entry: {}", entry.getName());

				BufferedReader reader = new BufferedReader(new InputStreamReader(tarInput, StandardCharsets.UTF_8));

				String line;

				while ((line = reader.readLine()) != null) {

					if (line.trim().isEmpty())
						continue;

					try {

						JsonNode jsonNode = objectMapper.readTree(line);

						ReturnGzJsonStorage entity = new ReturnGzJsonStorage();
						entity.setReturnFileDetailPrimaryId(returnFileDetailPrimaryId);
						entity.setReturnFileCountPrimaryId(returnFileCountPrimaryId);
						entity.setFilePath(gzFile.getAbsolutePath());
						entity.setJsonData(jsonNode);
						entity.setFileNumber(fileNum);
						entity.setSequenceNumber(sequenceNumber++);
						entity.setDt(date);
						entity.setCategory(application);
						entity.setInsertDt(new Timestamp(System.currentTimeMillis()));

						batchList.add(entity);
						successCount++;

						if (batchList.size() == 500) {
							returnGzJsonStorageRepository.saveAll(batchList);
							batchList.clear();
						}

					} catch (Exception jsonEx) {
						log.error("❌ Invalid JSON inside TAR | entry={} | reason={}", entry.getName(),
								jsonEx.getMessage());
					}
				}
			}

			if (!batchList.isEmpty()) {
				returnGzJsonStorageRepository.saveAll(batchList);
			}

			long time = System.currentTimeMillis() - start;

			log.info("✔ TAR.GZ Extraction Completed | totalSaved={} | time={}ms", successCount, time);

			// ✅ Store file path for later processing
			DateReturnGzFilePath filePathEntity = new DateReturnGzFilePath();

			filePathEntity.setReturnFileDetailPrimaryId(returnFileDetailPrimaryId);
			filePathEntity.setReturnFileCountPrimaryId(returnFileCountPrimaryId);
			filePathEntity.setFilePath(gzFile.getAbsolutePath());
			filePathEntity.setApplication(application);
			filePathEntity.setDt(date);
			filePathEntity.setIsProcessed(false);
			filePathEntity.setSequenceNumber(successCount);
			dateReturnGzFilePathRepository.save(filePathEntity);

			log.info("📌 File path stored for later processing: {}", gzFile.getAbsolutePath());

		} catch (Exception e) {

			log.error("🔥 Failed to extract TAR.GZ file={}", gzFile.getAbsolutePath(), e);
			throw e;
		}
	}

	// ====================SAVE FUNCTIONALITY=============================//

	public long saveDataFromJsonToDb(String application) {

		long start = System.currentTimeMillis();
		log.info("▶ START JSON ingestion | app={}", application);

		int attempt = 1;

		while (attempt <= HARD_MAX_RETRY) {
			List<DateReturnGzFilePath> list = dateReturnGzFilePathRepository
					.findTop100ByApplicationAndIsProcessedFalseOrderByIdAsc(application);

			if (list.isEmpty())
				break;

			log.info("🔁 Attempt {}/{} | Pending Files={}", attempt, HARD_MAX_RETRY, list.size());

			ExecutorService pool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

			for (int i = 0; i < list.size(); i += BATCH_SIZE) {

				int s = i;
				int e = Math.min(i + BATCH_SIZE, list.size());

				pool.submit(() -> processBatch(list, s, e, application));
			}

			shutdown(pool);

			// long pending = commonFileDetailsRepository.countByIsProcessedFalse();
			long pending = dateReturnGzFilePathRepository.countByApplicationAndIsProcessedFalse(application);

			log.info("✔ Attempt {} completed | Remaining={}", attempt, pending);

			if (pending <= 1)
				break;

			attempt++;
		}

		long time = System.currentTimeMillis() - start;

		log.info("🏁 END JSON ingestion | time={}ms", time);

		return dateReturnGzFilePathRepository.countByApplicationAndIsProcessedFalse(application);
	}

	private void processBatch(List<DateReturnGzFilePath> list, int start, int end, String application) {

		ObjectMapper mapper = new ObjectMapper();

		for (int i = start; i < end; i++) {

			DateReturnGzFilePath file = list.get(i);

			try {

				boolean status = processFileByApplication(application, file.getFilePath(), mapper);

				file.setIsProcessed(status);
				dateReturnGzFilePathRepository.save(file);

			} catch (Exception ex) {

				log.error("❌ File failed → {}", file.getFilePath(), ex);
			}
		}
	}

	private boolean processFileByApplication(String application, String gzFilePath, ObjectMapper mapper)
			throws Exception {

		File file = new File(gzFilePath);

		try (GZIPInputStream gzipInputStream = new GZIPInputStream(new FileInputStream(file));
				TarArchiveInputStream tarInput = new TarArchiveInputStream(gzipInputStream)) {

			TarArchiveEntry entry;

			while ((entry = tarInput.getNextTarEntry()) != null) {

				if (entry.isDirectory())
					continue;

				BufferedReader reader = new BufferedReader(new InputStreamReader(tarInput, StandardCharsets.UTF_8));

				String line;

				while ((line = reader.readLine()) != null) {

					if (line.trim().isEmpty())
						continue;

					switch (application.toLowerCase()) {

					case "gstr7":
						gstr7Repository.save(mapper.readValue(line, Gstr7.class));
						break;

					case "gstr1":
						return gstr1Repository.save(mapper.readValue(file, Gstr1.class)).getGstin().length() > 0;

					case "gstr1a":
						return gstr1ARepository.save(mapper.readValue(file, Gstr1A.class)).getGstin().length() > 0;

					case "gstr2b":
						return gstr2bRepository.save(mapper.readValue(file, Gstr2b.class)).getGstin().length() > 0;

					case "gstr3b":
						return gstr3bRepository.save(mapper.readValue(file, Gstr3b.class)).getGstin().length() > 0;

					case "gstr4":
						return gstr4Repository.save(mapper.readValue(file, Gstr4.class)).getGstin().length() > 0;

					case "gstr5":
						return gstr5Repository.save(mapper.readValue(file, Gstr5.class)).getGstin().length() > 0;

//					case "gstr7":
//						return gstr7Repository.save(mapper.readValue(file, Gstr7.class)).getGstin().length() > 0;

					case "gstr8":
						return gstr8Repository.save(mapper.readValue(file, Gstr8.class)).getGstin().length() > 0;

					case "gstr9a":
						return gstr9aRepository.save(mapper.readValue(file, Gstr9A.class)).getGstin().length() > 0;

					case "gstr98a":
						return gstr98aRepository.save(mapper.readValue(file, Gstr98a.class)).getGstin().length() > 0;

					case "gstr9c":
						return gstr9cRepository.save(mapper.readValue(file, Gstr9c.class)).getFilDt().length() > 0;

					case "gstr9":
						return gstr9Repository.save(mapper.readValue(file, Gstr9.class)).getGstin().length() > 0;

					case "gstr10":
						return gstr10Repository.save(mapper.readValue(file, Gstr10.class)).getGstin().length() > 0;

					case "gstr11":
						return gstr11Repository.save(mapper.readValue(file, Gstr11.class)).getGstin().length() > 0;

					case "cmp08":
						return cmp8Repository.save(mapper.readValue(file, Cmp8.class)).getGstin().length() > 0;

					case "itc02":
						return itc2Repository.save(mapper.readValue(file, Itc2.class)).getGstin().length() > 0;

					case "payment":
						return paymentRepository.save(mapper.readValue(file, Payment.class)).getId() > 0;

					default:
						log.error("❌ Unsupported application: {}", application);
						return false;
					}
				}
			}
		}

		return true;
	}

	private void shutdown(ExecutorService pool) {

		pool.shutdown();

		try {
			if (!pool.awaitTermination(1, TimeUnit.HOURS)) {
				pool.shutdownNow();
			}
		} catch (InterruptedException e) {
			pool.shutdownNow();
			Thread.currentThread().interrupt();
		}
	}

}
