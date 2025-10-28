package io.giftandgo.techtest.candidate.billsullivan.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.giftandgo.techtest.candidate.billsullivan.client.exceptions.*;
import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.function.Predicate;

import static io.giftandgo.techtest.candidate.billsullivan.utils.FunctionalUtilLibrary.STRING_NULL_OR_BLANK;

@Component
public class IpApiClientImpl implements IpApiClient {

    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private static final String FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_2 = "/json/%s?fields=status,message,countryCode,hosting,as,org,isp";

    private static final String BACKEND_SERVER_FAILURE_JSON_PROPERTY_NAME = "status";
    private static final String BACKEND_SERVER_FAILURE_JSON_PROPERTY_VALUE = "fail";

    private final ObjectMapper objectMapper;
    private final RestClient defaultRestClient;

    public IpApiClientImpl(
            RestClient restClient,
            ObjectMapper objectMapper) {
        this.defaultRestClient = restClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public IpApiResponse validateForWhitelistedIpAddress(String checkThisIpAddress) throws RuntimeException {
        if (STRING_NULL_OR_BLANK.test(checkThisIpAddress)) throw new MyAppR4jException("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+checkThisIpAddress);
        try {
            String httpResponseRawString =
                    defaultRestClient
                            .get()
                            .uri(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_2,checkThisIpAddress))
                            .retrieve()
                            .onStatus(HttpStatusCode::is1xxInformational, (httpRequest, httpResponse) -> { throw new MyApplicationInformationalException("server side informational error occurred"); })
                            .onStatus(HttpStatusCode::is3xxRedirection, (httpRequest, httpResponse) -> { throw new MyApplicationRedirectException("server side redirect error occurred"); })
                            .onStatus(HttpStatusCode::is4xxClientError, (httpRequest, httpResponse) -> { throw new MyApplicationClientException("server side client(code,implementation,JWT-token) error occurred"); })
                            .onStatus(HttpStatusCode::is5xxServerError, (httpRequest, httpResponse) -> { throw new MyApplicationServerException("server side server(unexpected error in server) error occurred"); })
                            .toEntity(String.class)
                            .getBody();
            if (STRING_NULL_OR_BLANK.test(httpResponseRawString)) throw new MyAppR4jException("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to string returned from the backend server being null/empty/blank value was "+httpResponseRawString);
            if (DETECT_STATUS_FAIL_WITHIN_JSON_STRING.test(httpResponseRawString)) throw new MyAppR4jException("IpApiClientImpl about check the json response from the backend server for failed json format. this condition was detected. exiting. cannot process.");
            return objectMapper.readValue(httpResponseRawString, IpApiResponse.class);
        } catch (RuntimeException runtimeException) {
            log.error("IpApiClient|doValidateForWhitelistedIpAddress threw RuntimeException with message = {}", runtimeException.getMessage());
            throw new MyAppR4jException(runtimeException.getMessage(), runtimeException);
        } catch (JsonProcessingException jsonProcessingException) {
            log.error("IpApiClient|doValidateForWhitelistedIpAddress threw JsonProcessingException with message = {}", jsonProcessingException.getMessage());
            throw new MyAppR4jException(jsonProcessingException.getMessage(), jsonProcessingException);
        }
    }

    private static final Predicate<String> DETECT_STATUS_FAIL_WITHIN_JSON_STRING = jsonString ->
        jsonString.contains(BACKEND_SERVER_FAILURE_JSON_PROPERTY_NAME) && jsonString.contains(BACKEND_SERVER_FAILURE_JSON_PROPERTY_VALUE);
}
