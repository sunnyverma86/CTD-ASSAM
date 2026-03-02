package com.deloitte.service.support;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import com.deloitte.common.bean.GSTCommonResponseBean;
import com.deloitte.common.constant.Constants;
import com.deloitte.common.entity.APIDetails;
import com.deloitte.common.entity.MasterData;
import com.deloitte.service.impl.APIDetailsImpl;

@Component
public class CommonServiceGstrImplSupport {

	@Autowired
	protected APIDetailsImpl apiDetailsImpl;

	public HttpHeaders getDefaultHeaders(MasterData masterData, String authToken, String apiContentType) {
		HttpHeaders headers = new HttpHeaders();
		headers.set("clientid", masterData.getClientId());
		headers.set("client-secret", masterData.getClientSecret());
		headers.set("username", masterData.getUserName());
		headers.set("state-cd", masterData.getStateCd());
		headers.set("auth-token", authToken);
		headers.set("content-type", apiContentType);
		return headers;
	}

	public Map<String, String> getParamsForGetReturnFileCount(APIDetails apiDetails, MasterData masterData, String date,
			String application) {
		Map<String, String> params = new HashMap<String, String>();
		params.put("action", apiDetails.getApiAction());
		params.put("state_cd", masterData.getStateCd());
		params.put("date", date);
		if (application.equalsIgnoreCase("cmp08")) {
			params.put("type", "CM8");
		} else if (application.equalsIgnoreCase("gstr10")) {
			params.put("type", "R10");
		} else if (application.equalsIgnoreCase("gstr1a")) {
			params.put("type", "R1A");
		} else if (application.equalsIgnoreCase("gstr1")) {
			params.put("type", "R1");
		} else if (application.equalsIgnoreCase("gstr3b")) {
			params.put("type", "R3B");
		} else if (application.equalsIgnoreCase("gstr4")) {
			params.put("type", "R4");
		} else if (application.equalsIgnoreCase("gstr5")) {
			params.put("type", "R5");
		} else if (application.equalsIgnoreCase("gstr7")) {
			params.put("type", "R7");
		} else if (application.equalsIgnoreCase("gstr8")) {
			params.put("type", "R8");
		} else if (application.equalsIgnoreCase("gstr98a")) {
			params.put("type", "R98A");
		} else if (application.equalsIgnoreCase("gstr9c")) {
			params.put("type", "R9C");
		} else if (application.equalsIgnoreCase("gstr9")) {
			params.put("type", "R9");
		} else if (application.equalsIgnoreCase("itc02")) {
			params.put("type", "ITC02");
		} else if (application.equalsIgnoreCase("pmt")) {
			params.put("type", "PMT");
		} else if (application.equalsIgnoreCase("gstr2b")) {
			params.put("type", "R2B");
		} else if (application.equalsIgnoreCase("gstr3")) {
			params.put("type", "R3");
		} else if (application.equalsIgnoreCase("gstr11")) {
			params.put("type", "R11");
		} else if (application.equalsIgnoreCase("gstr12")) {
			params.put("type", "R12");
		} else if (application.equalsIgnoreCase("gstr13")) {
			params.put("type", "R13");
		} else if (application.equalsIgnoreCase("gstr14")) {
			params.put("type", "R14");
		} else if (application.equalsIgnoreCase("gstr1r3b")) {
			params.put("type", "R1R3B");
		} else if (application.equalsIgnoreCase("gstr9a")) {
			params.put("type", "R9A");
		} else if (application.equalsIgnoreCase("gstr2b")) {
			params.put("type", "R2B");
		} else if (application.equalsIgnoreCase("gstr14")) {
			params.put("type", "R1R3B");
		} else if (application.equalsIgnoreCase("payment")) { // new add
			params.put("type", "EODCIN"); // new add
		} else {
			params.put("type", "--");
		}

		return params;
	}

	public Map<String, String> getParamsForGetReturnFileDetails(APIDetails apiDetails, MasterData masterData,
			String date, String application) {
		Map<String, String> params = new HashMap<String, String>();
		params.put("action", apiDetails.getApiAction());
		params.put("state_cd", masterData.getStateCd());
		params.put("date", date);
		if (application.equalsIgnoreCase("cmp08")) {
			params.put("type", "CM8");
		} else if (application.equalsIgnoreCase("gstr10")) {
			params.put("type", "R10");
		} else if (application.equalsIgnoreCase("gstr1a")) {
			params.put("type", "R1A");
		} else if (application.equalsIgnoreCase("gstr1")) {
			params.put("type", "R1");
		} else if (application.equalsIgnoreCase("gstr3b")) {
			params.put("type", "R3B");
		} else if (application.equalsIgnoreCase("gstr4")) {
			params.put("type", "R4");
		} else if (application.equalsIgnoreCase("gstr5")) {
			params.put("type", "R5");
		} else if (application.equalsIgnoreCase("gstr7")) {
			params.put("type", "R7");
		} else if (application.equalsIgnoreCase("gstr8")) {
			params.put("type", "R8");
		} else if (application.equalsIgnoreCase("gstr98a")) {
			params.put("type", "R98A");
		} else if (application.equalsIgnoreCase("gstr9c")) {
			params.put("type", "R9C");
		} else if (application.equalsIgnoreCase("gstr9")) {
			params.put("type", "R9");
		} else if (application.equalsIgnoreCase("itc02")) {
			params.put("type", "ITC02");
		} else if (application.equalsIgnoreCase("pmt")) {
			params.put("type", "PMT");
		} else if (application.equalsIgnoreCase("gstr2b")) {
			params.put("type", "R2B");
		} else if (application.equalsIgnoreCase("gstr3")) {
			params.put("type", "R3");
		} else if (application.equalsIgnoreCase("gstr11")) {
			params.put("type", "R11");
		} else if (application.equalsIgnoreCase("gstr12")) {
			params.put("type", "R12");
		} else if (application.equalsIgnoreCase("gstr13")) {
			params.put("type", "R13");
		} else if (application.equalsIgnoreCase("gstr14")) {
			params.put("type", "R14");
		} else if (application.equalsIgnoreCase("gstr1r3b")) {
			params.put("type", "R1R3B");
		} else if (application.equalsIgnoreCase("gstr9a")) {
			params.put("type", "R9A");
		} else if (application.equalsIgnoreCase("gstr2b")) {
			params.put("type", "R2B");
		} else if (application.equalsIgnoreCase("payment")) { // new add
			params.put("type", "EODCIN"); // new add
		}

		else {
			params.put("type", "--");
		}
		return params;
	}

	public String extractErrorMessage(GSTCommonResponseBean response) {

		if (response == null) {
			return "Null response received from GST server";
		}

		if (response.getError() != null && response.getError().get("message") != null) {
			return response.getError().get("message");
		}

		return response.toString();
	}

	public APIDetails resolveApiDetails(String application) {// count

		if ("gstr2b".equalsIgnoreCase(application)) {
			return apiDetailsImpl.findByName(Constants.GET_RETURN_FILE_COUNT_GSTR2B);

		} else if ("payment".equalsIgnoreCase(application)) {
			return apiDetailsImpl.findByName(Constants.GET_PAYMENT_FILE_COUNT);

		} else {
			return apiDetailsImpl.findByName(Constants.GET_RETURN_FILE_COUNT);
		}
	}

	public APIDetails resolveFileDetailsApi(String application) {// detail

		if ("gstr2b".equalsIgnoreCase(application)) {
			return apiDetailsImpl.findByName(Constants.GET_RETURN_FILE_DETAIL_GSTR2B);

		} else if ("payment".equalsIgnoreCase(application)) {
			return apiDetailsImpl.findByName(Constants.GET_PAYMENT_FILE_DETAIL);

		} else {
			return apiDetailsImpl.findByName(Constants.GET_RETURN_FILE_DETAIL);
		}
	}

}
