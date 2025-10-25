package io.giftandgo.techtest.candidate.billsullivan.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import io.giftandgo.techtest.candidate.billsullivan.client.exceptions.MyAppR4jException;
import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestClient;

import java.util.function.Supplier;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
public class IpApiClientIntegrationTest {

    private static final String VALID_AND_WELL_FORMED_IP_ADDRESS = "86.154.60.78";
    private static final String INVALID_IP_ADDRESS = "86.154.6x0.78333";

    private WireMockServer wireMockServer;

    private IpApiClientImpl ipApiClient;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        wireMockServer = new WireMockServer(options().dynamicPort());
        wireMockServer.start();
        configureFor("localhost", wireMockServer.port());
        RestClient restClient = RestClient.create("http://localhost:"+wireMockServer.port());
        ipApiClient = new IpApiClientImpl(
                restClient,
                objectMapper);
    }

    private static final String FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3 = "/json/%s?fields=status,message,countryCode,hosting,as,org,isp";

    @AfterEach
    void teardown() {
        wireMockServer.stop();
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckSuccessful() throws JsonProcessingException {
        // given
        IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));

        // when
        IpApiResponse ipApiHttpResponse = ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
        // then
        assertThat(ipApiResponseWireMock.toString()).isEqualTo(ipApiHttpResponse.toString());
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailDueToInvalidIpAddressFormat() throws JsonProcessingException {
        // given
        IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));

        // when+then
        assertThatThrownBy(() -> ipApiClient.doValidateForWhitelistedIpAddress(INVALID_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("server side client(code,implementation,JWT-token) error occurred");
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailDueToNullIpAddress() throws JsonProcessingException {
        // given
        IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));

        // when+then
        assertThatThrownBy(() -> ipApiClient.doValidateForWhitelistedIpAddress(null)).isInstanceOf(MyAppR4jException.class).hasMessageContaining("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value");
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailDueToEmptyStringIpAddress() throws JsonProcessingException {
        // given
        IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));

        // when+then
        assertThatThrownBy(() -> ipApiClient.doValidateForWhitelistedIpAddress("")).isInstanceOf(MyAppR4jException.class).hasMessageContaining("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value");
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailDueToBlankStringIpAddress() throws JsonProcessingException {
        // given
        IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));

        // when+then
        assertThatThrownBy(() -> ipApiClient.doValidateForWhitelistedIpAddress("    ")).isInstanceOf(MyAppR4jException.class).hasMessageContaining("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value");
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailedDueToReturnedJsonInvalidFormat() throws JsonProcessingException {
        // given
        IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody("{\"key\":\"key1\",\"value\":\"value1\"}")));

        // when+then
        assertThatThrownBy(() -> ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessageContaining("Unrecognized field \"key\"");
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailedDueToServerReturns400() throws JsonProcessingException {
        // given
        IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(400)));

        // when+then
        assertThatThrownBy(() -> ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("server side client(code,implementation,JWT-token) error occurred");
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailedDueToServerReturns401() throws JsonProcessingException {
        // given
        IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(401)));

        // when+then
        assertThatThrownBy(() -> ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("server side client(code,implementation,JWT-token) error occurred");
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailedDueToServerReturns403() throws JsonProcessingException {
        // given
        IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(403)));

        // when+then
        assertThatThrownBy(() -> ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("server side client(code,implementation,JWT-token) error occurred");
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailedDueToServerReturns404() throws JsonProcessingException {
        // given
        IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(404)));

        // when+then
        assertThatThrownBy(() -> ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("server side client(code,implementation,JWT-token) error occurred");
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailedDueToServerReturns500() throws JsonProcessingException {
        // given
        IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(500)));

        // when+then
        assertThatThrownBy(() -> ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("server side server(unexpected error in server) error occurred");
    }

    private static final Supplier<IpApiResponse> populateIpApiResponse = () ->
                IpApiResponse
                        .builder()
                        .status("success")
                        .hosting(false)
                        .isp("AWWS")
                        .as("AWWS")
                        .org("AWWS")
                        .countryCode("GB")
                        .build();
}
