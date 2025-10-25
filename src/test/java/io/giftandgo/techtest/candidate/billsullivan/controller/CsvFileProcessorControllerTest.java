package io.giftandgo.techtest.candidate.billsullivan.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import java.util.function.Supplier;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class CsvFileProcessorControllerTest {

    private static final String FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3 = "/json/%s?fields=status,message,countryCode,hosting,as,org,isp";

    private final String END_OF_LINE = "\n";
    private final String FILENAME_TO_BE_UPLOADED = "file-being-uploaded";
    private final String TEXT_PLAIN_MIME_TYPE ="text/plain";

    private static final String MY_APP_UPLOAD_TO_THIS_ENDPOINT = "/api/file-content";

    private static final String VALID_AND_WELL_FORMED_IP_ADDRESS = "127.0.0.1";

    private MockMvc mockMvc;

    private WireMockServer wireMockServer;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        wireMockServer = new WireMockServer(options().port(8089));
        wireMockServer.start();
        configureFor("localhost", wireMockServer.port());
    }

    @AfterEach
    void teardown() {
        wireMockServer.stop();
    }

    @Test
    void testFileUploadSuccess() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = populateMockMultipartFileSucceed.get();

        IpApiResponse ipApiResponseWireMock = populateIpApiResponseInControllerIntTest.get();
        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));
        // when
        byte[] resultingByteArray =
            mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                    .andExpect(status().isOk())
                    .andReturn()
                    .getResponse()
                    .getContentAsByteArray();

        // then
        String downloadedText = new String(resultingByteArray);
        assertThat(downloadedText).isNotNull();

        String respSuccessful = responseSuccessfulSuccessful.get();

        assertThat(respSuccessful).isEqualTo(downloadedText);
    }

    @Test
    void testFileUploadInvalidFailedDueToResponseJsonInvalidFormat() throws Exception {

        // given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = populateMockMultipartFileInvalidate.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody("{\"key\":\"key1\",\"status\":\"fail\"}")));

        // when+then
            mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                    .andExpect(status().isBadRequest());
    }


    @Test
    void testFileUploadThenFailedDueToIpApiReturning400() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = populateMockMultipartFileSucceed.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(400)));
        // when+then
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isBadRequest());
    }

    @Test
    void testFileUploadThenFailedDueToIpApiReturning401() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = populateMockMultipartFileSucceed.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(401)));
        // when+then
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isBadRequest());
    }

    @Test
    void testFileUploadThenFailedDueToIpApiReturning403() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = populateMockMultipartFileSucceed.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(403)));
        // when+then
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isBadRequest());
    }

    @Test
    void testFileUploadThenFailedDueToIpApiReturning404() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = populateMockMultipartFileSucceed.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(404)));
        // when+then
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isBadRequest());
    }

    @Test
    void testFileUploadThenFailedDueToIpApiReturning500() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = populateMockMultipartFileSucceed.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(500)));
        // when+then
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isBadRequest());
    }

    @Test
    void testFileUploadRespondWithChinaCountryCodeFail() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = populateMockMultipartFileSucceed.get();

        IpApiResponse ipApiResponseWireMock = populateIpApiResponseInControllerWithChinaCountryCodeIntTest.get();
        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));
        // when+then
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isForbidden());
    }

    @Test
    void testFileUploadRespondWithDataProviderAwsFail() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = populateMockMultipartFileSucceed.get();

        IpApiResponse ipApiResponseWireMock = populateIpApiResponseInControllerWithDataProviderAwsIntTest.get();
        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));
        // when
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isForbidden());
    }

    private final Supplier<String> responseSuccessfulSuccessful = () -> {
        String s0 = "John Smith|Rides A Bike|12.1";
        String s1 = "Mike Smith|Drives an SUV|95.5";
        String s2 = "Jenny Walters|Rides A Scooter|15.3";
        return s0 + END_OF_LINE + s1 + END_OF_LINE + s2;
    };

    private final Supplier<String> responseSuccessfulFailure = () -> {
        String s0 = "John Smith|Rides A Bike|12.1";
        return s0 + END_OF_LINE;
    };

    private final Supplier<MockMultipartFile> populateMockMultipartFileSucceed = () -> {
        StringBuffer fileContent = new StringBuffer();
        fileContent.append("18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1");
        fileContent.append(END_OF_LINE);
        fileContent.append("3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5");
        fileContent.append(END_OF_LINE);
        fileContent.append("1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3");
        fileContent.append(END_OF_LINE);

        return new MockMultipartFile(
                FILENAME_TO_BE_UPLOADED,
                "EntryFile.txt",
                TEXT_PLAIN_MIME_TYPE,
                fileContent.toString().getBytes());
    };

    private final Supplier<MockMultipartFile> populateMockMultipartFileInvalidate = () -> {
        StringBuffer fileContent = new StringBuffer();
        fileContent.append("18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1");
        fileContent.append(END_OF_LINE);
        fileContent.append("3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7777|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5");
        fileContent.append(END_OF_LINE);
        fileContent.append("1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados Avocates|Rides A Scooter|8.5|15.3");
        fileContent.append(END_OF_LINE);

        return new MockMultipartFile(
                FILENAME_TO_BE_UPLOADED,
                "EntryFile.txt",
                TEXT_PLAIN_MIME_TYPE,
                fileContent.toString().getBytes());
    };

    private static final Supplier<IpApiResponse> populateIpApiResponseInControllerIntTest = () ->
            IpApiResponse
                    .builder()
                    .status("success")
                    .hosting(false)
                    .isp("AWWS")
                    .as("AWWS")
                    .org("AWWS")
                    .countryCode("GB")
                    .build();

    private static final Supplier<IpApiResponse> populateIpApiResponseInControllerWithChinaCountryCodeIntTest = () ->
            IpApiResponse
                    .builder()
                    .status("success")
                    .hosting(false)
                    .isp("AWWS")
                    .as("AWWS")
                    .org("AWWS")
                    .countryCode("CN")
                    .build();

    private static final Supplier<IpApiResponse> populateIpApiResponseInControllerWithDataProviderAwsIntTest = () ->
            IpApiResponse
                    .builder()
                    .status("success")
                    .hosting(false)
                    .isp("AWS")
                    .as("AWS")
                    .org("AWS")
                    .countryCode("GB")
                    .build();
}
