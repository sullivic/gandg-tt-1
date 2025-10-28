package io.giftandgo.techtest.candidate.billsullivan.facade;

import io.giftandgo.techtest.candidate.billsullivan.client.exceptions.MyAppR4jException;
import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;
import io.giftandgo.techtest.candidate.billsullivan.database.AuditDatabaseService;
import io.giftandgo.techtest.candidate.billsullivan.service.IpApiServiceImpl;
import io.giftandgo.techtest.candidate.billsullivan.service.MultipleLineProcessorServiceImpl;
import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import io.vavr.control.Either;
import org.assertj.core.api.Condition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

//NOTE: Bill very MUCH DOES WANT TO TAKE OUT commonalities here, the Mockito.when(), .verify() and asserts into another re-usable function
//NOTE: but i ran out of time.
@ExtendWith(MockitoExtension.class)
public class CsvFileProcessorFacadeTest {

    @Mock
    private IpApiServiceImpl ipApiService;
    @Mock
    private MultipleLineProcessorServiceImpl multipleLineProcessorService;
    @Mock
    private AuditDatabaseService auditDatabaseService;

    private CsvFileProcessorFacade csvFileProcessorFacade;

    @BeforeEach
    public void setup() {
        csvFileProcessorFacade = new CsvFileProcessorFacadeImpl(ipApiService, multipleLineProcessorService, auditDatabaseService, "\n", "|");
    }

    private static final Supplier<IpApiResponse> POPULATE_AWS_UK_API_RESPONSE = () ->
                IpApiResponse
                        .builder()
                        .countryCode("UK")
                        .org("AWS")
                        .as("Mr AWS boy")
                        .isp("My Mr AWS boy who is not allowed on this service")
                        .build();

    @Test
    public void failureCouldNotRetrieveIpWhitelistedMetadata() {

        String randomIpAddress = "86.154.60.78";
        List<String> linesInSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
                );

        // given
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(randomIpAddress)).thenThrow(new MyAppR4jException("A server side problem occurred when trying to retrieve the metadata to validate Ip address. Cannot process"));

        // when
        assertThatThrownBy(() -> csvFileProcessorFacade.checkIpWhitelistedThenProcessUploadedFileContents(linesInSingleFile, randomIpAddress)).isInstanceOf(MyAppR4jException.class).hasMessage("A server side problem occurred when trying to retrieve the metadata to validate Ip address. Cannot process");

        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(randomIpAddress);
    }

    @Test
    public void failureFoundToBeOnABannedDataCentre() {

        String randomIpAddress = "86.154.60.78";
        List<String> linesInSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        // given
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();

        when(ipApiService.retrieveThenValidateIpIsWhitelisted(randomIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(true);

        // when
        Either<String, Optional<List<OutputFileServiceDto>>> resultEither = csvFileProcessorFacade.checkIpWhitelistedThenProcessUploadedFileContents(linesInSingleFile, randomIpAddress);

        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(randomIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        assertThat(resultEither).isNotNull();
        assertThat(resultEither.isLeft()).isTrue();
        String errorMessage = resultEither.getLeft();
        assertThat("The data-centre-provider associated with your Ip-address is banned from using this Restful endpoint api uri").isEqualTo(errorMessage);
    }

    @Test
    public void failureFoundToBeOnABannedCountryCode() {

        String randomIpAddress = "86.154.60.78";
        List<String> linesInSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        // given
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();

        when(ipApiService.retrieveThenValidateIpIsWhitelisted(randomIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(ipApiService.incomingRequestMatchesBannedIpAddressList(ipApiResponse.getCountryCode())).thenReturn(true);

        // when
        Either<String, Optional<List<OutputFileServiceDto>>> resultEither = csvFileProcessorFacade.checkIpWhitelistedThenProcessUploadedFileContents(linesInSingleFile, randomIpAddress);

        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(randomIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(ipApiService).incomingRequestMatchesBannedIpAddressList(ipApiResponse.getCountryCode());
        assertThat(resultEither).isNotNull();
        assertThat(resultEither.isLeft()).isTrue();
        String errorMessage = resultEither.getLeft();
        assertThat("The country-code associated with your Ip is banned from using this Restful endpoint").isEqualTo(errorMessage);
    }



    @Test
    public void failureErrorWhileProcessingMultipleLinesOfUploadedFile() {
        // given
        String randomIpAddress = "86.154.60.78";
        List<String> linesInSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();

        when(ipApiService.retrieveThenValidateIpIsWhitelisted(randomIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(ipApiService.incomingRequestMatchesBannedIpAddressList(ipApiResponse.getCountryCode())).thenReturn(false);
        when(multipleLineProcessorService.handleAllLinesOfUploadedFile(linesInSingleFile, "UK", "My Mr AWS boy who is not allowed on this service")).thenReturn(Optional.empty());

        // when
        Either<String, Optional<List<OutputFileServiceDto>>> resultEither = csvFileProcessorFacade.checkIpWhitelistedThenProcessUploadedFileContents(linesInSingleFile, randomIpAddress);

        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(randomIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(ipApiService).incomingRequestMatchesBannedIpAddressList(ipApiResponse.getCountryCode());
        verify(multipleLineProcessorService).handleAllLinesOfUploadedFile(linesInSingleFile, "UK", "My Mr AWS boy who is not allowed on this service");
        assertThat(resultEither).isNotNull();
        assertThat(resultEither.isRight()).isTrue();
        Optional<List<OutputFileServiceDto>> outFileServiceDtosOptional = resultEither.get();
        assertThat(outFileServiceDtosOptional).isEmpty();
    }


    @Test
    public void successfullyProcessedAndReturned() {

        // given
        String randomIpAddress = "86.154.60.78";
        List<String> linesInSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();

        OutputFileServiceDto outputFileServiceDto =
                OutputFileServiceDto
                        .builder()
                        .transport("Driving My Car")
                        .topSpeed(154.67f)
                        .fullName("John Doe")
                        .build();
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(randomIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(ipApiService.incomingRequestMatchesBannedIpAddressList(ipApiResponse.getCountryCode())).thenReturn(false);
        when(multipleLineProcessorService.handleAllLinesOfUploadedFile(linesInSingleFile, "UK", "My Mr AWS boy who is not allowed on this service")).thenReturn(Optional.of(List.of(outputFileServiceDto)));

        // when
        Either<String, Optional<List<OutputFileServiceDto>>> resultEither = csvFileProcessorFacade.checkIpWhitelistedThenProcessUploadedFileContents(linesInSingleFile, randomIpAddress);

        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(randomIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(ipApiService).incomingRequestMatchesBannedIpAddressList(ipApiResponse.getCountryCode());
        verify(multipleLineProcessorService).handleAllLinesOfUploadedFile(linesInSingleFile, "UK", "My Mr AWS boy who is not allowed on this service");
        assertThat(resultEither).isNotNull();
        assertThat(resultEither.isRight()).isTrue();
        Optional<List<OutputFileServiceDto>> outputFileServiceDtosOptional = resultEither.get();
        assertThat(outputFileServiceDtosOptional).isNotNull().isPresent();
        List<OutputFileServiceDto> outputFileServiceDtos = outputFileServiceDtosOptional.get();
        assertThat(outputFileServiceDtos).hasSize(1);
        assertThat(outputFileServiceDtos.stream().anyMatch(OUTPUT_FILE_SERVICE_DTO_CHECK)).isTrue();
    }

    private static final Supplier<OutputFileServiceDto> POPULATE_VALID_OUTPUT_FILE_SERVICE_DTO = () ->
                OutputFileServiceDto
                        .builder()
                        .transport("Driving My Car")
                        .topSpeed(154.67f)
                        .fullName("John Doe")
                        .build();

    @Test
    void validFileContentsSuccessfulDownloadFile() throws IOException {
        // given
        String requestUri = "/my/dummy/file-upload";
        String requestIpAddress = "1.2.3.4";
        long httpRequestStartedAt = System.currentTimeMillis();
        List<String> allLinesOfSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(requestIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(auditDatabaseService.trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null)).thenReturn(Optional.empty());
        when(multipleLineProcessorService.handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp())).thenReturn(Optional.of(List.of(POPULATE_VALID_OUTPUT_FILE_SERVICE_DTO.get())));
        // when
        ResponseEntity<?> myResponseEntity = csvFileProcessorFacade.insideTryBufferedReaderBlock(allLinesOfSingleFile, requestUri, requestIpAddress, httpRequestStartedAt);
        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(requestIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(auditDatabaseService).trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null);
        verify(multipleLineProcessorService).handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp());
        assertThat(myResponseEntity).isNotNull();
        assertThat(myResponseEntity.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(200));
        assertThat(myResponseEntity.hasBody()).isTrue();
        assertThat(myResponseEntity.getBody()).isNotNull().isInstanceOf(ByteArrayResource.class);
        HttpHeaders httpHeaders = myResponseEntity.getHeaders();
        assertThat(httpHeaders)
                .hasEntrySatisfying(assertHttpHeadersEntrySatisfying);

        ByteArrayResource byteArrayResource = (ByteArrayResource) myResponseEntity.getBody();

        byte[] byteArrayDownloaded = byteArrayResource.getContentAsByteArray();

        String downloadedFileContents = new String(byteArrayDownloaded, StandardCharsets.US_ASCII);

        String expectDownloadedText = "John Doe|Driving My Car|154.67";

        assertThat(expectDownloadedText).isEqualTo(downloadedFileContents);
    }

    @Test
    void validFileContentsSuccessWithRequestUriNull() throws IOException {
        // given
        String requestUri = null;
        String requestIpAddress = "1.2.3.4";
        long httpRequestStartedAt = System.currentTimeMillis();
        List<String> allLinesOfSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(requestIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(auditDatabaseService.trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, null, null, requestIpAddress, null)).thenReturn(Optional.empty());
        when(multipleLineProcessorService.handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp())).thenReturn(Optional.of(List.of(POPULATE_VALID_OUTPUT_FILE_SERVICE_DTO.get())));
        // when
        ResponseEntity<?> myResponseEntity = csvFileProcessorFacade.insideTryBufferedReaderBlock(allLinesOfSingleFile, requestUri, requestIpAddress, httpRequestStartedAt);
        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(requestIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(auditDatabaseService).trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, null, null, requestIpAddress, null);
        verify(multipleLineProcessorService).handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp());
        assertThat(myResponseEntity).isNotNull();
        assertThat(myResponseEntity.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(200));
        assertThat(myResponseEntity.hasBody()).isTrue();
        assertThat(myResponseEntity.getBody()).isNotNull().isInstanceOf(ByteArrayResource.class);

        HttpHeaders httpHeaders = myResponseEntity.getHeaders();
        assertThat(httpHeaders)
                .hasEntrySatisfying(assertHttpHeadersEntrySatisfying);

        ByteArrayResource byteArrayResource = (ByteArrayResource) myResponseEntity.getBody();

        byte[] byteArrayDownloaded = byteArrayResource.getContentAsByteArray();

        String downloadedFileContents = new String(byteArrayDownloaded, StandardCharsets.US_ASCII);

        String expectDownloadedText = "John Doe|Driving My Car|154.67";

        assertThat(expectDownloadedText).isEqualTo(downloadedFileContents);
    }

    @Test
    void validFileContentsSuccessWithRequestIpAddressNull() throws IOException {
        // given
        String requestUri = "/my/dummy/file-upload";
        String requestIpAddress = null;
        long httpRequestStartedAt = System.currentTimeMillis();
        List<String> allLinesOfSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(requestIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(auditDatabaseService.trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null)).thenReturn(Optional.empty());
        when(multipleLineProcessorService.handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp())).thenReturn(Optional.of(List.of(POPULATE_VALID_OUTPUT_FILE_SERVICE_DTO.get())));
        // when
        ResponseEntity<?> myResponseEntity = csvFileProcessorFacade.insideTryBufferedReaderBlock(allLinesOfSingleFile, requestUri, requestIpAddress, httpRequestStartedAt);
        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(requestIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(auditDatabaseService).trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null);
        verify(multipleLineProcessorService).handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp());
        assertThat(myResponseEntity).isNotNull();
        assertThat(myResponseEntity.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(200));
        assertThat(myResponseEntity.hasBody()).isTrue();
        assertThat(myResponseEntity.getBody()).isNotNull().isInstanceOf(ByteArrayResource.class);

        HttpHeaders httpHeaders = myResponseEntity.getHeaders();
        assertThat(httpHeaders)
                .hasEntrySatisfying(assertHttpHeadersEntrySatisfying);

        ByteArrayResource byteArrayResource = (ByteArrayResource) myResponseEntity.getBody();

        byte[] byteArrayDownloaded = byteArrayResource.getContentAsByteArray();

        String downloadedFileContents = new String(byteArrayDownloaded, StandardCharsets.US_ASCII);

        String expectDownloadedText = "John Doe|Driving My Car|154.67";

        assertThat(expectDownloadedText).isEqualTo(downloadedFileContents);
    }

    @Test
    void validFileContentsSuccessWithHttpRequestStartedAtZero() throws IOException {
        // given
        String requestUri = "/my/dummy/file-upload";
        String requestIpAddress = "1.2.3.4";
        long httpRequestStartedAt = 0L;
        List<String> allLinesOfSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(requestIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(auditDatabaseService.trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null)).thenReturn(Optional.empty());
        when(multipleLineProcessorService.handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp())).thenReturn(Optional.of(List.of(POPULATE_VALID_OUTPUT_FILE_SERVICE_DTO.get())));
        // when
        ResponseEntity<?> myResponseEntity = csvFileProcessorFacade.insideTryBufferedReaderBlock(allLinesOfSingleFile, requestUri, requestIpAddress, httpRequestStartedAt);
        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(requestIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(auditDatabaseService).trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null);
        verify(multipleLineProcessorService).handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp());
        assertThat(myResponseEntity).isNotNull();
        assertThat(myResponseEntity.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(200));
        assertThat(myResponseEntity.hasBody()).isTrue();
        assertThat(myResponseEntity.getBody()).isNotNull().isInstanceOf(ByteArrayResource.class);

        HttpHeaders httpHeaders = myResponseEntity.getHeaders();
        assertThat(httpHeaders)
                .hasEntrySatisfying(assertHttpHeadersEntrySatisfying);

        ByteArrayResource byteArrayResource = (ByteArrayResource) myResponseEntity.getBody();

        byte[] byteArrayDownloaded = byteArrayResource.getContentAsByteArray();

        String downloadedFileContents = new String(byteArrayDownloaded, StandardCharsets.US_ASCII);

        String expectDownloadedText = "John Doe|Driving My Car|154.67";

        assertThat(expectDownloadedText).isEqualTo(downloadedFileContents);
    }

    @Test
    void validFileContentsSuccessWithAllLinesEmptyList() throws IOException {
        // given
        String requestUri = "/my/dummy/file-upload";
        String requestIpAddress = "1.2.3.4";
        long httpRequestStartedAt = System.currentTimeMillis();
        List<String> allLinesOfSingleFile = Collections.emptyList();
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(requestIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(auditDatabaseService.trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri,null, requestIpAddress, null)).thenReturn(Optional.empty());
        when(multipleLineProcessorService.handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp())).thenReturn(Optional.of(List.of(POPULATE_VALID_OUTPUT_FILE_SERVICE_DTO.get())));
        // when
        ResponseEntity<?> myResponseEntity = csvFileProcessorFacade.insideTryBufferedReaderBlock(allLinesOfSingleFile, requestUri, requestIpAddress, httpRequestStartedAt);
        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(requestIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(auditDatabaseService).trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null);
        verify(multipleLineProcessorService).handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp());
        assertThat(myResponseEntity).isNotNull();
        assertThat(myResponseEntity.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(200));
        assertThat(myResponseEntity.hasBody()).isTrue();
        assertThat(myResponseEntity.getBody()).isNotNull().isInstanceOf(ByteArrayResource.class);

        HttpHeaders httpHeaders = myResponseEntity.getHeaders();
        assertThat(httpHeaders)
                .hasEntrySatisfying(assertHttpHeadersEntrySatisfying);

        ByteArrayResource byteArrayResource = (ByteArrayResource) myResponseEntity.getBody();

        byte[] byteArrayDownloaded = byteArrayResource.getContentAsByteArray();

        String downloadedFileContents = new String(byteArrayDownloaded, StandardCharsets.US_ASCII);

        String expectDownloadedText = "John Doe|Driving My Car|154.67";

        assertThat(expectDownloadedText).isEqualTo(downloadedFileContents);

    }

    @Test
    void validFileContentsSuccessWithAllLinesNull() throws IOException {
        // given
        String requestUri = "/my/dummy/file-upload";
        String requestIpAddress = "1.2.3.4";
        long httpRequestStartedAt = System.currentTimeMillis();
        List<String> allLinesOfSingleFile = null;
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(requestIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(auditDatabaseService.trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null)).thenReturn(Optional.empty());
        when(multipleLineProcessorService.handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp())).thenReturn(Optional.of(List.of(POPULATE_VALID_OUTPUT_FILE_SERVICE_DTO.get())));
        // when
        ResponseEntity<?> myResponseEntity = csvFileProcessorFacade.insideTryBufferedReaderBlock(allLinesOfSingleFile, requestUri, requestIpAddress, httpRequestStartedAt);
        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(requestIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(auditDatabaseService).trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null);
        verify(multipleLineProcessorService).handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp());
        assertThat(myResponseEntity).isNotNull();
        assertThat(myResponseEntity.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(200));
        assertThat(myResponseEntity.hasBody()).isTrue();
        assertThat(myResponseEntity.getBody()).isNotNull().isInstanceOf(ByteArrayResource.class);

        HttpHeaders httpHeaders = myResponseEntity.getHeaders();
        assertThat(httpHeaders)
                .hasEntrySatisfying(assertHttpHeadersEntrySatisfying);

        ByteArrayResource byteArrayResource = (ByteArrayResource) myResponseEntity.getBody();

        byte[] byteArrayDownloaded = byteArrayResource.getContentAsByteArray();

        String downloadedFileContents = new String(byteArrayDownloaded, StandardCharsets.US_ASCII);

        String expectDownloadedText = "John Doe|Driving My Car|154.67";

        assertThat(expectDownloadedText).isEqualTo(downloadedFileContents);
    }


    @Test
    void invalidFileContentsSuccessfulDownloadFile() throws IOException {
        // given
        String requestUri = "/my/dummy/file-upload";
        String requestIpAddress = "1.2.3.4";
        long httpRequestStartedAt = System.currentTimeMillis();
        List<String> allLinesOfSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D142|John Smith|Likes Apricots|Rides A Bike And Another Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7222|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters Peterson|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(requestIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(auditDatabaseService.trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null)).thenReturn(Optional.empty());
        when(multipleLineProcessorService.handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp())).thenReturn(Optional.of(List.of(POPULATE_VALID_OUTPUT_FILE_SERVICE_DTO.get())));
        // when
        ResponseEntity<?> myResponseEntity = csvFileProcessorFacade.insideTryBufferedReaderBlock(allLinesOfSingleFile, requestUri, requestIpAddress, httpRequestStartedAt);
        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(requestIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(auditDatabaseService).trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null);
        verify(multipleLineProcessorService).handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp());
        assertThat(myResponseEntity).isNotNull();
        assertThat(myResponseEntity.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(200));
        assertThat(myResponseEntity.hasBody()).isTrue();
        assertThat(myResponseEntity.getBody()).isNotNull().isInstanceOf(ByteArrayResource.class);
        HttpHeaders httpHeaders = myResponseEntity.getHeaders();
        assertThat(httpHeaders)
                .hasEntrySatisfying(assertHttpHeadersEntrySatisfying);

        ByteArrayResource byteArrayResource = (ByteArrayResource) myResponseEntity.getBody();

        byte[] byteArrayDownloaded = byteArrayResource.getContentAsByteArray();

        String downloadedFileContents = new String(byteArrayDownloaded, StandardCharsets.US_ASCII);

        String expectDownloadedText = "John Doe|Driving My Car|154.67";

        assertThat(expectDownloadedText).isEqualTo(downloadedFileContents);
    }

    @Test
    void validFileContentsFailBackendServerNotAvailable() throws IOException {
        // given
        String requestUri = "/my/dummy/file-upload";
        String requestIpAddress = "1.2.3.4";
        long httpRequestStartedAt = System.currentTimeMillis();
        List<String> allLinesOfSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(requestIpAddress)).thenThrow(new MyAppR4jException("Backend Server was offline or unavailable"));
        // when
        assertThatThrownBy(() -> csvFileProcessorFacade.insideTryBufferedReaderBlock(allLinesOfSingleFile, requestUri, requestIpAddress, httpRequestStartedAt)).isInstanceOf(MyAppR4jException.class).hasMessage("Backend Server was offline or unavailable");
        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(requestIpAddress);
    }

    @Test
    void validFileContentsFailedMatchesBannedDataCentre() throws IOException {
        // given
        String requestUri = "/my/dummy/file-upload";
        String requestIpAddress = "1.2.3.4";
        long httpRequestStartedAt = System.currentTimeMillis();
        List<String> allLinesOfSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(requestIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(true);
        when(auditDatabaseService.trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.FORBIDDEN, requestUri, null, requestIpAddress, null)).thenReturn(Optional.empty());
        // when
        ResponseEntity<?> myResponseEntity = csvFileProcessorFacade.insideTryBufferedReaderBlock(allLinesOfSingleFile, requestUri, requestIpAddress, httpRequestStartedAt);
        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(requestIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(auditDatabaseService).trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.FORBIDDEN, requestUri, null, requestIpAddress, null);
        assertThat(myResponseEntity).isNotNull();
        assertThat(myResponseEntity.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(403));
        assertThat(myResponseEntity.hasBody()).isTrue();
        assertThat(myResponseEntity.getBody()).isNotNull().isInstanceOf(String.class);

        String body = (String) myResponseEntity.getBody();

        assertThat("The data-centre-provider associated with your Ip-address is banned from using this Restful endpoint api uri").isEqualTo(body);
    }

    @Test
    void validFileContentsFailDuringAuditingReturnsRuntimeException() throws IOException {
        // given
        String requestUri = "/my/dummy/file-upload";
        String requestIpAddress = "1.2.3.4";
        long httpRequestStartedAt = System.currentTimeMillis();
        List<String> allLinesOfSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        IpApiResponse ipApiResponse = POPULATE_AWS_UK_API_RESPONSE.get();
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(requestIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(auditDatabaseService.trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null)).thenReturn(Optional.of(new RuntimeException("Server side problem occurred")));
        when(multipleLineProcessorService.handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp())).thenReturn(Optional.of(List.of(POPULATE_VALID_OUTPUT_FILE_SERVICE_DTO.get())));
        // when
        ResponseEntity<?> myResponseEntity = csvFileProcessorFacade.insideTryBufferedReaderBlock(allLinesOfSingleFile, requestUri, requestIpAddress, httpRequestStartedAt);
        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(requestIpAddress);
        verify(ipApiService).incomingRequestMatchesBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(auditDatabaseService).trustedSaveToAuditTable(httpRequestStartedAt, HttpStatus.OK, requestUri, null, requestIpAddress, null);
        verify(multipleLineProcessorService).handleAllLinesOfUploadedFile(allLinesOfSingleFile, ipApiResponse.getCountryCode(), ipApiResponse.getIsp());
        assertThat(myResponseEntity).isNotNull();
        assertThat(myResponseEntity.getStatusCode()).isEqualTo(HttpStatusCode.valueOf(200));
        assertThat(myResponseEntity.hasBody()).isTrue();
        assertThat(myResponseEntity.getBody()).isNotNull().isInstanceOf(ByteArrayResource.class);
        HttpHeaders httpHeaders = myResponseEntity.getHeaders();
        assertThat(httpHeaders)
                .hasEntrySatisfying(assertHttpHeadersEntrySatisfying);

        ByteArrayResource byteArrayResource = (ByteArrayResource) myResponseEntity.getBody();

        byte[] byteArrayDownloaded = byteArrayResource.getContentAsByteArray();

        String downloadedFileContents = new String(byteArrayDownloaded, StandardCharsets.US_ASCII);

        String expectDownloadedText = "John Doe|Driving My Car|154.67";

        assertThat(expectDownloadedText).isEqualTo(downloadedFileContents);
    }


    @Test
    void validFileContentsFailedRetrievingMetadataForHttpRequest() throws IOException {
        // given
        String requestUri = "/my/dummy/file-upload";
        String requestIpAddress = "1.2.3.4";
        long httpRequestStartedAt = System.currentTimeMillis();
        List<String> allLinesOfSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        when(ipApiService.retrieveThenValidateIpIsWhitelisted(requestIpAddress)).thenThrow(new MyAppR4jException("Could not retrieve ip-whitelist metadata"));
        // when
        assertThatThrownBy(() -> csvFileProcessorFacade.insideTryBufferedReaderBlock(allLinesOfSingleFile, requestUri, requestIpAddress, httpRequestStartedAt)).isInstanceOf(MyAppR4jException.class).hasMessage("Could not retrieve ip-whitelist metadata");
        // then
        verify(ipApiService).retrieveThenValidateIpIsWhitelisted(requestIpAddress);
    }

    private final Condition<Map.Entry<String, List<String>>> assertHttpHeadersEntrySatisfying = new Condition<Map.Entry<String, List<String>>>(
            mapEntry -> {

                    String key = mapEntry.getKey();
                    List<String> values = mapEntry.getValue();

                    // QUICK and dirty. assume the key/values are not null
                    return
                        "Content-Disposition".equals(key)
                        &&
                        values.contains("attachment; filename=OutcomeFile.txt");
        },
        "assert the TheHttpHeader"
    );

    private static final Predicate<OutputFileServiceDto> OUTPUT_FILE_SERVICE_DTO_CHECK = outputFileServiceDto ->
        outputFileServiceDto.getTransport().equals("Driving My Car")
        &&
        outputFileServiceDto.getFullName().equals("John Doe")
        &&
        outputFileServiceDto.getTopSpeed().equals(154.67f);
}
