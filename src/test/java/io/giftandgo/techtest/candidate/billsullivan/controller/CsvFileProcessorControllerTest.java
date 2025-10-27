package io.giftandgo.techtest.candidate.billsullivan.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
//import com.github.tomakehurst.wiremock.client.WireMock;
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

//import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.client.WireMock.configureFor;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// NOTE: kind of ran out of time here. would be great to take out commonalities and put into a re-usable function.
@SpringBootTest
@Transactional
@ActiveProfiles("test")
public class CsvFileProcessorControllerTest {

    private static final String API_RESPONSE_STATUS_SUCCESS = "success";
    private static final String FAKE_AWS_DATA_CENTRE_PROVIDER_CONST = "AWWS";
    private static final String REAL_AWS_DATA_CENTRE_PROVIDER_CONST = "AWS";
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
    void fileUploadSuccess() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = POPULATE_MOCK_MULTIPART_FILE_SUCCEED.get();

        IpApiResponse ipApiResponseWireMock = POPULATE_IP_API_RESPONSE_IN_CONTROLLER_INT_TEST.get();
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

        verify(getRequestedFor(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS))));
    }

    @Test
    void fileUploadInvalidFailedDueToResponseJsonInvalidFormat() throws Exception {

        // given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = POPULATE_MOCK_MULTIPART_FILE_INVALIDATE.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody("{\"key\":\"key1\",\"status\":\"fail\"}")));

        // when+then
            mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                    .andExpect(status().isBadRequest());

        verify(getRequestedFor(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS))));
//                .willReturn(aResponse()
//                        .withStatus(200)
//                        .withBody("{\"key\":\"key1\",\"status\":\"fail\"}")));
    }


    @Test
    void fileUploadThenFailedDueToIpApiReturning400() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = POPULATE_MOCK_MULTIPART_FILE_SUCCEED.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(400)));
        // when+then
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isBadRequest());

        verify(getRequestedFor(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS))));
//                .willReturn(aResponse()
//                        .withStatus(400)));
    }

    @Test
    void fileUploadThenFailedDueToIpApiReturning401() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = POPULATE_MOCK_MULTIPART_FILE_SUCCEED.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(401)));
        // when+then
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isBadRequest());

        verify(getRequestedFor(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS))));
//                .willReturn(aResponse()
//                        .withStatus(401)));
    }

    @Test
    void fileUploadThenFailedDueToIpApiReturning403() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = POPULATE_MOCK_MULTIPART_FILE_SUCCEED.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(403)));
        // when+then
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isBadRequest());

        verify(getRequestedFor(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS))));
//                .willReturn(aResponse()
//                        .withStatus(403)));
    }

    @Test
    void fileUploadThenFailedDueToIpApiReturning404() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = POPULATE_MOCK_MULTIPART_FILE_SUCCEED.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(404)));
        // when+then
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isBadRequest());

        verify(getRequestedFor(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS))));
//                .willReturn(aResponse()
//                        .withStatus(404)));
    }

    @Test
    void fileUploadThenFailedDueToIpApiReturning500() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = POPULATE_MOCK_MULTIPART_FILE_SUCCEED.get();

        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(500)));
        // when+then
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isBadRequest());

        verify(getRequestedFor(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS))));
//                .willReturn(aResponse()
//                        .withStatus(500)));
    }

    @Test
    void fileUploadRespondWithChinaCountryCodeFail() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = POPULATE_MOCK_MULTIPART_FILE_SUCCEED.get();

        IpApiResponse ipApiResponseWireMock = POPULATE_UP_API_RESPONSE_IN_CONTROLLER_WITH_CHINA_COUNTRY_CODE_INT_TEST.get();
        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));
        // when+then
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isForbidden());

        verify(getRequestedFor(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS))));
//                .willReturn(aResponse()
//                        .withStatus(200)
//                        .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));
    }

    @Test
    void fileUploadRespondWithDataProviderAwsFail() throws Exception {

        //given
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        MockMultipartFile mockMultipartFile = POPULATE_MOCK_MULTIPART_FILE_SUCCEED.get();

        IpApiResponse ipApiResponseWireMock = POPULATE_IP_API_RESPONSE_IN_CONTROLLER_WITH_DATA_PROVIDER_AWS_INT_TEST.get();
        stubFor(get(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));
        // when
                mockMvc.perform(multipart(MY_APP_UPLOAD_TO_THIS_ENDPOINT).file(mockMultipartFile))
                        .andExpect(status().isForbidden());

        verify(getRequestedFor(urlEqualTo(String.format(FORMAT_OF_URL_RETRIEVE_WHITELIST_IP_STATUS_3, VALID_AND_WELL_FORMED_IP_ADDRESS))));
//                .willReturn(aResponse()
//                        .withStatus(200)
//                        .withBody(objectMapper.writeValueAsString(ipApiResponseWireMock))));
    }

    private final Supplier<String> responseSuccessfulSuccessful = () -> {
        String s0 = "John Smith|Rides A Bike|12.1";
        String s1 = "Mike Smith|Drives an SUV|95.5";
        String s2 = "Jenny Walters|Rides A Scooter|15.3";
        return s0 + END_OF_LINE + s1 + END_OF_LINE + s2;
    };

//    private final Supplier<String> responseSuccessfulFailure = () -> {
//        String s0 = "John Smith|Rides A Bike|12.1";
//        return s0 + END_OF_LINE;
//    };

    private final Supplier<MockMultipartFile> POPULATE_MOCK_MULTIPART_FILE_SUCCEED = () -> {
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

    private final Supplier<MockMultipartFile> POPULATE_MOCK_MULTIPART_FILE_INVALIDATE = () -> {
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

    private static final Supplier<IpApiResponse> POPULATE_IP_API_RESPONSE_IN_CONTROLLER_INT_TEST = () ->
            IpApiResponse
                    .builder()
                    .status(API_RESPONSE_STATUS_SUCCESS)
                    .hosting(false)
                    .isp(FAKE_AWS_DATA_CENTRE_PROVIDER_CONST)
                    .as(FAKE_AWS_DATA_CENTRE_PROVIDER_CONST)
                    .org(FAKE_AWS_DATA_CENTRE_PROVIDER_CONST)
                    .countryCode("GB")
                    .build();

    private static final Supplier<IpApiResponse> POPULATE_UP_API_RESPONSE_IN_CONTROLLER_WITH_CHINA_COUNTRY_CODE_INT_TEST = () ->
            IpApiResponse
                    .builder()
                    .status(API_RESPONSE_STATUS_SUCCESS)
                    .hosting(false)
                    .isp(FAKE_AWS_DATA_CENTRE_PROVIDER_CONST)
                    .as(FAKE_AWS_DATA_CENTRE_PROVIDER_CONST)
                    .org(FAKE_AWS_DATA_CENTRE_PROVIDER_CONST)
                    .countryCode("CN")
                    .build();

    private static final Supplier<IpApiResponse> POPULATE_IP_API_RESPONSE_IN_CONTROLLER_WITH_DATA_PROVIDER_AWS_INT_TEST = () ->
            IpApiResponse
                    .builder()
                    .status(API_RESPONSE_STATUS_SUCCESS)
                    .hosting(false)
                    .isp(REAL_AWS_DATA_CENTRE_PROVIDER_CONST)
                    .as(REAL_AWS_DATA_CENTRE_PROVIDER_CONST)
                    .org(REAL_AWS_DATA_CENTRE_PROVIDER_CONST)
                    .countryCode("GB")
                    .build();
}
