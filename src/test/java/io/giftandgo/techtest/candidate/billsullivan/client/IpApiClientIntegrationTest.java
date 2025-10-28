package io.giftandgo.techtest.candidate.billsullivan.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import io.giftandgo.techtest.candidate.billsullivan.client.exceptions.MyAppR4jException;
import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.function.Consumer;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
public class IpApiClientIntegrationTest {

    private static final String LOCALHOST_DOMAIN_NAME_CONST = "localhost";
    private static final String FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3 = "/json/%s?fields=status,message,countryCode,hosting,as,org,isp";

    private static final String VALID_AND_WELL_FORMED_IP_ADDRESS = "86.154.60.78";
    private static final String INVALID_IP_ADDRESS = "86.154.6x0.78333";

    private static final String COUNTY_CODE_GB_CONST = "GB";
    private static final String BACKEND_SERVER_JSON_RESPONSE_STATUS_SUCCESS = "success";
    private static final String FAKE_AWS_DATA_CENTRE_PROVIDER = "AWWS";

    private final IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();

    private WireMockServer wireMockServer;

    private IpApiClientImpl ipApiClient;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        wireMockServer = new WireMockServer(options().dynamicPort());
        wireMockServer.start();
        configureFor(LOCALHOST_DOMAIN_NAME_CONST, wireMockServer.port());
        RestClient restClient = RestClient.create("http://"+LOCALHOST_DOMAIN_NAME_CONST+":"+wireMockServer.port());
        ipApiClient = new IpApiClientImpl(
                restClient,
                objectMapper);
    }

    @AfterEach
    void teardown() {
        wireMockServer.stop();
    }

    @Test
    void retrieveMetadataForIpWhitelisting_Successful() {
        // given
        SENDS_VALID_IP_ADDRESS_RETURNS_200_SUCCESSFUL_JSON_RESPONSE_PAYLOAD.accept(objectMapper, ipApiResponseWireMock);

        // when
        IpApiResponse ipApiHttpResponse = ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
        // then
        assertThat(ipApiResponseWireMock.toString()).isEqualTo(ipApiHttpResponse.toString());
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToInvalidIpAddressFormat() {
        // given
        SENDS_VALID_IP_ADDRESS_RETURNS_200_SUCCESSFUL_JSON_RESPONSE_PAYLOAD.accept(objectMapper, ipApiResponseWireMock);

        // when+then
        assertThatThrownBy(() -> ipApiClient.validateForWhitelistedIpAddress(INVALID_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("server side client(code,implementation,JWT-token) error occurred");
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToNullIpAddress() {
        // given
        SENDS_VALID_IP_ADDRESS_RETURNS_200_SUCCESSFUL_JSON_RESPONSE_PAYLOAD.accept(objectMapper, ipApiResponseWireMock);

        // when+then
        assertThatThrownBy(() -> ipApiClient.validateForWhitelistedIpAddress(null)).isInstanceOf(MyAppR4jException.class).hasMessageContaining("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value");
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToEmptyStringIpAddress() {
        // given
        SENDS_VALID_IP_ADDRESS_RETURNS_200_SUCCESSFUL_JSON_RESPONSE_PAYLOAD.accept(objectMapper, ipApiResponseWireMock);

        // when+then
        assertThatThrownBy(() -> ipApiClient.validateForWhitelistedIpAddress("")).isInstanceOf(MyAppR4jException.class).hasMessageContaining("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value");
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToBlankStringIpAddress() {
        // given
        SENDS_VALID_IP_ADDRESS_RETURNS_200_SUCCESSFUL_JSON_RESPONSE_PAYLOAD.accept(objectMapper, ipApiResponseWireMock);

        // when+then
        assertThatThrownBy(() -> ipApiClient.validateForWhitelistedIpAddress("    ")).isInstanceOf(MyAppR4jException.class).hasMessageContaining("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value");
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToReturnedJsonInvalidFormat() {
        // given
        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody("{\"key\":\"key1\",\"value\":\"value1\"}")));

        // when+then
        assertThatThrownBy(() -> ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessageContaining("Unrecognized field \"key\"");
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToServerReturns400() {
        // given
        STUB_FOR_ERROR_HTTP_STATUS_CODE_RETURNED.accept(400);

        // when+then
        assertThatThrownBy(() -> ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("server side client(code,implementation,JWT-token) error occurred");
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToServerReturns401() {
        // given
        STUB_FOR_ERROR_HTTP_STATUS_CODE_RETURNED.accept(401);

        // when+then
        assertThatThrownBy(() -> ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("server side client(code,implementation,JWT-token) error occurred");
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToServerReturns403() {
        // given
        STUB_FOR_ERROR_HTTP_STATUS_CODE_RETURNED.accept(403);

        // when+then
        assertThatThrownBy(() -> ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("server side client(code,implementation,JWT-token) error occurred");
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToServerReturns404() {
        // given
        STUB_FOR_ERROR_HTTP_STATUS_CODE_RETURNED.accept(404);

        // when+then
        assertThatThrownBy(() -> ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("server side client(code,implementation,JWT-token) error occurred");
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToServerReturns500() {
        // given
        STUB_FOR_ERROR_HTTP_STATUS_CODE_RETURNED.accept(500);

        // when+then
        assertThatThrownBy(() -> ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("server side server(unexpected error in server) error occurred");
    }

    private static final Supplier<IpApiResponse> populateIpApiResponse = () ->
                IpApiResponse
                        .builder()
                        .status(BACKEND_SERVER_JSON_RESPONSE_STATUS_SUCCESS)
                        .hosting(false)
                        .isp(FAKE_AWS_DATA_CENTRE_PROVIDER)
                        .as(FAKE_AWS_DATA_CENTRE_PROVIDER)
                        .org(FAKE_AWS_DATA_CENTRE_PROVIDER)
                        .countryCode(COUNTY_CODE_GB_CONST)
                        .build();

    private static final Consumer<Integer> STUB_FOR_ERROR_HTTP_STATUS_CODE_RETURNED = failStatus ->
        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(failStatus)));

    private static final BiConsumer<ObjectMapper, IpApiResponse> SENDS_VALID_IP_ADDRESS_RETURNS_200_SUCCESSFUL_JSON_RESPONSE_PAYLOAD = (objectMapper, ipApiResponseWireMock) -> {
        try {
            stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                    .willReturn(aResponse()
                            .withStatus(HttpStatus.OK.value())
                            .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));
        } catch (JsonProcessingException jsonProcessingException) {
            throw new RuntimeException(jsonProcessingException);
        }
    };
}
