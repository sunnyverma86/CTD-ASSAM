package com.deloitte.service.impl;

import java.sql.Timestamp;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;

import com.deloitte.common.bean.GSTCommonResponseBean;
import com.deloitte.common.bean.Result;
import com.deloitte.common.constant.Constants;
import com.deloitte.common.entity.APIDetails;
import com.deloitte.common.entity.DateCountData;
import com.deloitte.common.entity.MasterData;
import com.deloitte.helper.REST.call.RestClientHelper;
import com.deloitte.repository.DateCountDataRepository;
import com.deloitte.returns.bean.ReturnFileCountResponseBean;
import com.deloitte.returns.bean.ReturnFileDetailsResponseBean;
import com.deloitte.returns.entity.GSTUserSession;
import com.deloitte.returns.entity.ReturnFileCountResponse;
import com.deloitte.returns.entity.ReturnFileDetailResponse;
import com.deloitte.returns.entity.recon.Recon;
import com.deloitte.returns.repository.ReconRepository;
import com.deloitte.returns.repository.ReturnDetailResponseRepository;
import com.deloitte.returns.repository.ReturnFileCountResponseRepository;
import com.deloitte.returns.service.AuthenticationHelper;
import com.deloitte.returns.service.GstUserSessionServices;
import com.deloitte.returns.service.MasterDataService;
import com.deloitte.service.support.AESEncryption;
import com.deloitte.service.support.CommonServiceGstrImplSupport;
import com.deloitte.service.support.FileDownloadHelperCommon;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
public class CommonServiceGstrImpl {

	@Autowired
	private MasterDataService masterDataService;

	@Autowired
	private GstUserSessionServices gstUserSessionServices;

	@Autowired
	private RestClientHelper restClient;

	@Autowired
	private CommonServiceGstrImplSupport commonServiceGstrImplSupport;

	@Autowired
	private AuthenticationHelper authenticationHelper;

	@Autowired
	private ReturnFileCountResponseRepository returnFileCountRepository;

	@Autowired
	private ReturnDetailResponseRepository returnDetailResponseRepository;

	@Autowired
	private DateCountDataRepository dateCountDataRepository;

	@Autowired
	private FileDownloadHelperCommon fileDownloadHelperCommon;

	@Autowired
	private APIDetailsImpl apiDetailsImpl;

	@Autowired
	private ReconRepository reconRepository;

	// 1
	public String getCommonGstrAndOtherDownloadAsm(String username, String date, String application, String info) {

		log.info("▶️ [START] getCommonGstrAndOtherDownloadAsm | username={}, date={}, application={}, info={}",
				username, date, application, info);

		long startTime = System.currentTimeMillis();

		try {
			// Step 1: Fetch Master Data
			MasterData masterData = masterDataService.getMasterdatabyName(username);// 1:1
			if (masterData == null) {
				log.error("❌ MasterData not found for username={}", username);
				throw new IllegalStateException("User not found in Master Data table");
			}

			// Step 2: Fetch User Session
			GSTUserSession gstUserSession = gstUserSessionServices.getUserSessionsByName(username);// 1:2
			if (gstUserSession == null) {
				log.error("❌ Session not authenticated for username={}", username);
				throw new IllegalStateException("Session not authenticated. Please authenticate first.");
			}

			// Step 3: Get File Count
			ReturnFileCountResponseBean fileCountResponse = getReturnFileCount(masterData, date, gstUserSession,
					application, info);// 1:3

			if (fileCountResponse == null || fileCountResponse.getNum_files() == null) {
				log.warn("⚠ No files available | username={}, date={}, application={}, info={}", username, date,
						application, info);
				return "No files available for download.";
			}

			log.info("📊 Total files available: {}", fileCountResponse.getNum_files());

			// Step 4: Fetch File Details & Download
			String response = getFileDetails(fileCountResponse, masterData, date, gstUserSession, application, info,
					fileCountResponse.getReturnFileCountId());// 1:4

			long timeTaken = System.currentTimeMillis() - startTime;

			log.info("✅ [SUCCESS] Download completed | username={} | Files={} | Time={} ms", username,
					fileCountResponse.getNum_files(), timeTaken);

			return response;

		} catch (Exception ex) {
			log.error("🔥 System error occurred while processing download", ex);
			throw new RuntimeException("Download process failed", ex);
		}
	}

	// 1:3
	private ReturnFileCountResponseBean getReturnFileCount(MasterData masterData, String date,
			GSTUserSession gstUserSession, String application, String info) {

		log.info("▶️ [START] getReturnFileCount | application={}, date={}, username={}", application, date,
				masterData.getUserName());

		long startTime = System.currentTimeMillis();
		ReturnFileCountResponseBean returnFileCountResponse = new ReturnFileCountResponseBean();
		ReturnFileCountResponse entity = new ReturnFileCountResponse();
		try {
			// Step 1: Resolve API Details
			APIDetails apiDetails = commonServiceGstrImplSupport.resolveApiDetails(application);// 1:3:1
			log.debug("Resolved API → name={}, url={}", apiDetails.getApiName(), apiDetails.getApiUrlParameters());

			// Step 2: Build Headers
			HttpHeaders headers = commonServiceGstrImplSupport.getDefaultHeaders(masterData,
					gstUserSession.getAuthToken(), apiDetails.getApiContentType());// 1:3:2

			log.debug("Headers prepared successfully for username={}", masterData.getUserName());

			// Step 3: Build URI
			Map<String, String> params = commonServiceGstrImplSupport.getParamsForGetReturnFileCount(apiDetails,
					masterData, date, application);// 1:3:3

			String fullPath = authenticationHelper
					.getUriWithParam(authenticationHelper.getFullPath(masterData, apiDetails), params);// 1:3:4

			log.info("Calling GST API → {}", fullPath);

			// Step 4: API Call
			entity.setTy(application);
			entity.setInsertDt(new Timestamp(System.currentTimeMillis()));
			GSTCommonResponseBean response = restClient.get(fullPath, GSTCommonResponseBean.class, headers);

			if (response != null && "1".equals(response.getStatus_cd())) {

				log.info("GST API success response received");

				// Step 5: Decrypt & Parse Response
				String decodedData = AESEncryption.baseDecode(response.getData());

				returnFileCountResponse = new ObjectMapper().readValue(decodedData, ReturnFileCountResponseBean.class);
				entity.setEodClosed(returnFileCountResponse.getEod_closed());
				entity.setNumFiles(Integer.parseInt(returnFileCountResponse.getNum_files()));
				// entity.setDt(returnFileCountResponse.getDate()); //date
				entity.setDt(date); // date
				entity.setIsSuccess(true);
				entity.setMsg("SUCCESS");
				log.info("✔ File count received → num_files={}", returnFileCountResponse.getNum_files());

			} else {
				String errorMsg = commonServiceGstrImplSupport.extractErrorMessage(response);
				entity.setDt(date); // date
				entity.setIsSuccess(false);
				entity.setMsg(errorMsg);
				log.error("❌ GST API returned failure | application={}, date={}, error={}", application, date,
						errorMsg);
			}

		} catch (JsonProcessingException ex) {
			entity.setIsSuccess(false);
			entity.setMsg(ex.getMessage());
			log.error("❌ JSON parsing error | application={}, date={}", application, date, ex);

		} catch (Exception ex) {
			entity.setIsSuccess(false);
			entity.setMsg(ex.getMessage());
			log.error("🔥 System exception while calling GST file count API | application={}, date={}", application,
					date, ex);
		}
		ReturnFileCountResponse savedEntity = returnFileCountRepository.save(entity);
		long timeTaken = System.currentTimeMillis() - startTime;
		log.info("⏱️ getReturnFileCount completed | Time={} ms", timeTaken);
		returnFileCountResponse.setReturnFileCountId(savedEntity.getReturnFileCountId());
		return returnFileCountResponse;
	}

	// 1:4
	private String getFileDetails(ReturnFileCountResponseBean returnFileCountResponseBean, MasterData masterData,
			String date, GSTUserSession gstUserSessions, String application, String info, Long returnFileCountId) {

		log.info("▶️ [START] getFileDetails | totalFiles={}, application={}, date={}",
				returnFileCountResponseBean.getNum_files(), application, date);

		long startTime = System.currentTimeMillis();
		String response = StringUtils.EMPTY;

		try {

			APIDetails apiDetails = commonServiceGstrImplSupport.resolveFileDetailsApi(application);// 1:4:1

			HttpHeaders headers = commonServiceGstrImplSupport.getDefaultHeaders(masterData,
					gstUserSessions.getAuthToken(), apiDetails.getApiContentType());// 1:4:2

			int totalFiles = Integer.parseInt(returnFileCountResponseBean.getNum_files());

			for (int fileNum = totalFiles; fileNum > 0; fileNum--) {

				String fileNumValue = String.valueOf(fileNum);

				if (isAlreadyProcessed(date, application, fileNumValue)) {// 1:4:3
					continue;
				}

				Map<String, String> params = commonServiceGstrImplSupport.getParamsForGetReturnFileDetails(apiDetails,
						masterData, date, application);

				params.put("file_num", fileNumValue);

				String apiPath = authenticationHelper
						.getUriWithParam(authenticationHelper.getFullPath(masterData, apiDetails), params);

				GSTCommonResponseBean responseBean = restClient.get(apiPath, GSTCommonResponseBean.class, headers);
				ReturnFileDetailsResponseBean fileDetails = null;
				// 🔥 Create entity object
				ReturnFileDetailResponse entity = new ReturnFileDetailResponse();
				entity.setReturnFileCountId(returnFileCountId);
				entity.setFileNum(fileNum);
				entity.setDt(date);
				entity.setInsertDt(new Timestamp(System.currentTimeMillis()));

				if (responseBean != null && "1".equals(responseBean.getStatus_cd())) {

					fileDetails = new ObjectMapper().readValue(AESEncryption.baseDecode(responseBean.getData()),
							ReturnFileDetailsResponseBean.class);

					entity.setCnt(Integer.parseInt(fileDetails.getCnt()));
					entity.setUrl(fileDetails.getUrl());
					entity.setHash(fileDetails.getHash());
					entity.setIsSuccess(true);
					entity.setMsg("SUCCESS");

				} else {

					String errorMsg = commonServiceGstrImplSupport.extractErrorMessage(responseBean);
					
					entity.setIsSuccess(false);
					entity.setMsg(errorMsg);
				}

				// ✅ Save into database
				ReturnFileDetailResponse ReturnFileDetailResponseOutput = returnDetailResponseRepository.save(entity);

				Long returnFilecountId = ReturnFileDetailResponseOutput.getReturnFileCountId();
				Long returnFileDetailId = ReturnFileDetailResponseOutput.getReturnFileDetailId();
				response = saveDownloadedFile(fileDetails, date, fileNumValue, application, returnFilecountId,
						returnFileDetailId);

				updateFileProcessStatus(date, application, fileNumValue, response);
			}

		} catch (Exception ex) {
			log.error("🔥 System exception while processing file details | date={}, application={}", date, application,
					ex);
		}

		long timeTaken = System.currentTimeMillis() - startTime;

		log.info("✅ [END] getFileDetails completed | date={}, application={}, time={} ms", date, application,
				timeTaken);

		return response;
	}

	// 1:4:3
	private boolean isAlreadyProcessed(String date, String application, String fileNum) {

		Optional<DateCountData> existing = dateCountDataRepository.findByDateAndApplicationAndCountAndIsProcessed(date,
				application, fileNum, "Pass");

		return existing.isPresent();
	}

	private String saveDownloadedFile(ReturnFileDetailsResponseBean returnFileDetailsResponseBean, String date,
			String fileNumValue, String application, Long returnFilecountId, Long returnFileDetailId) {

		log.info("▶️ [START] saveDownloadedFile | app={} | date={} | fileNum={}", application, date, fileNumValue);

		Result result = null;

		try {

			if (returnFileDetailsResponseBean != null) {

				log.info("🌐 Download URL received | url={}", returnFileDetailsResponseBean.getUrl());

				long startTime = System.currentTimeMillis();

				result = fileDownloadHelperCommon.downloadAndProcessFileWithOutSaveInDb(
						returnFileDetailsResponseBean.getUrl(), date, fileNumValue, application, returnFilecountId,
						returnFileDetailId);// 1

				long endTime = System.currentTimeMillis();

				log.info(
						"✅ Download & Processing completed | app={} | date={} | fileNum={} | timeTaken={} ms | result={}",
						application, date, fileNumValue, (endTime - startTime), result);

			} else {

				log.error("❌ ReturnFileDetailsResponseBean is NULL | app={} | date={} | fileNum={}", application, date,
						fileNumValue);

				return application + " Return FileDetail Response having issue for date " + date;
			}

		} catch (Exception e) {

			log.error("❌ Exception while downloading & processing file | app={} | date={} | fileNum={} | error={}",
					application, date, fileNumValue, e.getMessage(), e);

			return application + " Exception thrown while processing Download and save at date " + date;
		}

		log.info("🏁 [END] saveDownloadedFile | app={} | date={} | fileNum={} | status=SUCCESS", application, date,
				fileNumValue);

		return result + " Files has been saved successfully for date " + date;
	}

	private void updateFileProcessStatus(String date, String application, String fileNum, String response) {

		Optional<DateCountData> optional = dateCountDataRepository.findByDateAndApplicationAndCount(date, application,
				fileNum);

		DateCountData data = optional.orElseGet(DateCountData::new);

		data.setCount(fileNum);
		data.setDate(date);
		data.setApplication(application);

		data.setIsProcessed(response.contains("success") ? "Pass" : "Fail");

		dateCountDataRepository.save(data);
	}

//=================RECON CODE===================//
	public String getReconFromGstn(String username, String date) {

		log.info("Method : getReconFromGstn");

		MasterData masterData = masterDataService.getMasterdatabyName(username);

		if (masterData == null) {
			log.error("User {} not found in Master Data table", username);
			throw new IllegalStateException("User not found: " + username);
		}

		GSTUserSession gstUserSession = gstUserSessionServices.getUserSessionsByName(username);

		if (gstUserSession == null) {
			log.error("Session not authenticated for user {}", username);
			throw new IllegalStateException(username + " session is not authenticated. Please authenticate.");
		}

		return getReturnFileCount(masterData, date, gstUserSession);
	}

	private String getReturnFileCount(MasterData masterData, String date, GSTUserSession gstUserSessions) {
		String msg = null;
		// String[] rtnTypes = { "R1", "R7", "CM8", "R3B", "R2B" }; // List of rtn_type
		// values
		String[] rtnTypes = { "CM8", "R1", "R1A", "R2B", "R3B", "R4", "R5", "R7", "R8", "R98A", "R9C", "R9", "R9A",
				"ITC02", "EODCIN" }; // List of rtn_type

		try {
			APIDetails apiDetailsForFileCount = apiDetailsImpl.findByName(Constants.GET_RETURN_RECON);

			for (String rtnType : rtnTypes) {
				try {

					HttpHeaders headersForFileCount = authenticationHelper.getDefaultHeaders(masterData,
							gstUserSessions.getAuthToken(), apiDetailsForFileCount.getApiContentType());

					Map<String, String> paramsForFileCount = getParamsForGetReturnFileCount(apiDetailsForFileCount,
							masterData, date);
					paramsForFileCount.put("rtn_type", rtnType); // Set the current rtn_type
					String pathForFileCount = authenticationHelper.getUriWithParam(
							authenticationHelper.getFullPath(masterData, apiDetailsForFileCount), paramsForFileCount);

					GSTCommonResponseBean responseEntity = restClient.get(pathForFileCount, GSTCommonResponseBean.class,
							headersForFileCount);

					if ("1".equals(responseEntity.getStatus_cd())) {
						try {

							byte[] decodedData = Base64.getDecoder().decode(responseEntity.getData());

							String decodedDataString = new String(decodedData, "UTF-8"); // Throws checked exception

							Recon recon = new ObjectMapper().readValue(decodedDataString, Recon.class);

							if (recon.getRtnTyp().length() > 1) {
								try {
									reconRepository.save(recon);
									msg = "Files have been saved successfully for rtn_type: " + rtnType;
								} catch (Exception e) {
									log.error("Error while saving Recon data for rtn_type {}: {}", rtnType,
											e.getMessage(), e);
									msg = "Error while saving Recon data for rtn_type: " + rtnType;
								}
							}
						} catch (JsonProcessingException e) {
							log.error("Error while reading JSON data for rtn_type {}: {}", rtnType, e.getMessage(), e);
							msg = "Error while reading JSON data for rtn_type: " + rtnType;
						}
					} else {
						// Handle error response
						String error = responseEntity.getError() != null ? responseEntity.getError().get("message")
								: responseEntity.toString();
						log.error("GST server error for rtn_type {} at {}: {}", rtnType, date, error);
						msg = "GST server error for rtn_type: " + rtnType;
					}
				} catch (Exception e) {
					log.error("Exception while processing Recon for rtn_type {} at date {}: {}", rtnType, date,
							e.getMessage(), e);
					msg = "Exception while processing Recon for rtn_type: " + rtnType;
				}
			}
		} catch (Exception e) {
			log.error("Exception while initializing API details for Recon Download file count: {}", e.getMessage(), e);
			msg = "Exception while initializing API details for Recon Download file count: " + e.getMessage();
		}
		return msg;
	}

	private Map<String, String> getParamsForGetReturnFileCount(APIDetails apiDetails, MasterData masterData,
			String date) {
		Map<String, String> params = new HashMap<String, String>();
		params.put("action", "RECONSUM");
		params.put("state_cd", masterData.getStateCd());
		params.put("filing_dt", date);
		return params;
	}

}
