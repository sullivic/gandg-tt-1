package io.giftandgo.techtest.candidate.billsullivan.facade;

import io.giftandgo.techtest.candidate.billsullivan.client.exceptions.MyAppR4jException;
import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;
import io.giftandgo.techtest.candidate.billsullivan.service.IpApiService;
import io.giftandgo.techtest.candidate.billsullivan.service.MultipleLineProcessorService;
import io.giftandgo.techtest.candidate.billsullivan.service.dto.OutputFileServiceDto;
import io.vavr.control.Either;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class CsvFileProcessorFacadeTest {

    @Mock
    private IpApiService ipApiService;
    @Mock
    private MultipleLineProcessorService multipleLineProcessorService;

    private CsvFileProcessorFacadeInterface csvFileProcessorFacade;

    @BeforeEach
    public void setup() {
        csvFileProcessorFacade = new CsvFileProcessorFacade(ipApiService, multipleLineProcessorService);
    }

    @Test
    public void failureDueToCouldNotRetrieveIpWhitelistedMetadataToValidate() {

        String randomIpAddress = "86.154.60.78";
        List<String> linesInSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
                );

        // given
        when(ipApiService.httpRetrieveAndValidateIpIsWhitelisted(randomIpAddress)).thenThrow(new MyAppR4jException("A server side problem occurred when trying to retrieve the metadata to validate Ip address. Cannot process"));

        // when
        assertThatThrownBy(() -> csvFileProcessorFacade.checkIpWhitelistedThenProcessUploadedFileContents(linesInSingleFile, randomIpAddress)).isInstanceOf(MyAppR4jException.class).hasMessage("A server side problem occurred when trying to retrieve the metadata to validate Ip address. Cannot process");

        // then
        verify(ipApiService).httpRetrieveAndValidateIpIsWhitelisted(randomIpAddress);
    }

    @Test
    public void failureDueToFoundToBeOnABannedDataCentre() {

        String randomIpAddress = "86.154.60.78";
        List<String> linesInSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        // given
        IpApiResponse ipApiResponse =
                IpApiResponse
                        .builder()
                        .countryCode("UK")
                        .org("AWS")
                        .as("Mr AWS boy")
                        .isp("My Mr AWS boy who is not allowed on this service")
                        .build();
        when(ipApiService.httpRetrieveAndValidateIpIsWhitelisted(randomIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingHttpRequestDoesMatchBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(true);

        // when
        Either<String, Optional<List<OutputFileServiceDto>>> resultEither = csvFileProcessorFacade.checkIpWhitelistedThenProcessUploadedFileContents(linesInSingleFile, randomIpAddress);

        // then
        verify(ipApiService).httpRetrieveAndValidateIpIsWhitelisted(randomIpAddress);
        verify(ipApiService).incomingHttpRequestDoesMatchBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        assertThat(resultEither).isNotNull();
        assertThat(resultEither.isLeft()).isTrue();
        String errorMessage = resultEither.getLeft();
        assertThat("The data-centre-provider associated with your Ip-address is banned from using this Restful endpoint api uri").isEqualTo(errorMessage);
    }

    @Test
    public void failureDueToFoundToBeOnABannedCountryCode() {

        String randomIpAddress = "86.154.60.78";
        List<String> linesInSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        // given
        IpApiResponse ipApiResponse =
                IpApiResponse
                        .builder()
                        .countryCode("UK")
                        .org("AWS")
                        .as("Mr AWS boy")
                        .isp("My Mr AWS boy who is not allowed on this service")
                        .build();
        when(ipApiService.httpRetrieveAndValidateIpIsWhitelisted(randomIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingHttpRequestDoesMatchBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(ipApiService.incomingHttpRequestDoesMatchBannedIpAddressList(ipApiResponse.getCountryCode())).thenReturn(true);

        // when
        Either<String, Optional<List<OutputFileServiceDto>>> resultEither = csvFileProcessorFacade.checkIpWhitelistedThenProcessUploadedFileContents(linesInSingleFile, randomIpAddress);

        // then
        verify(ipApiService).httpRetrieveAndValidateIpIsWhitelisted(randomIpAddress);
        verify(ipApiService).incomingHttpRequestDoesMatchBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(ipApiService).incomingHttpRequestDoesMatchBannedIpAddressList(ipApiResponse.getCountryCode());
        assertThat(resultEither).isNotNull();
        assertThat(resultEither.isLeft()).isTrue();
        String errorMessage = resultEither.getLeft();
        assertThat("The country-code associated with your Ip is banned from using this Restful endpoint").isEqualTo(errorMessage);
    }



    @Test
    public void failureDueToErrorWhileProcessingMultipleLinesOfUploadedFile() {
        // given
        String randomIpAddress = "86.154.60.78";
        List<String> linesInSingleFile = List.of(
                "18148426-89e1-11ee-b9d1-0242ac120002|1X1D14|John Smith|Likes Apricots|Rides A Bike|6.2|12.1",
                "3ce2d17b-e66a-4c1e-bca3-40eb1c9222c7|2X2D24|Mike Smith|Likes Grape|Drives an SUV|35.0|95.5",
                "1afb6f5d-a7c2-4311-a92d-974f3180ff5e|3X3D35|Jenny Walters|Likes Avocados|Rides A Scooter|8.5|15.3"
        );
        IpApiResponse ipApiResponse =
                IpApiResponse
                        .builder()
                        .countryCode("UK")
                        .org("AWS")
                        .as("Mr AWS boy")
                        .isp("My Mr AWS boy who is not allowed on this service")
                        .build();
        when(ipApiService.httpRetrieveAndValidateIpIsWhitelisted(randomIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingHttpRequestDoesMatchBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(ipApiService.incomingHttpRequestDoesMatchBannedIpAddressList(ipApiResponse.getCountryCode())).thenReturn(false);
        when(multipleLineProcessorService.handleAllLinesOfUploadedFile(linesInSingleFile, "UK", "My Mr AWS boy who is not allowed on this service")).thenReturn(Optional.empty());

        // when
        Either<String, Optional<List<OutputFileServiceDto>>> resultEither = csvFileProcessorFacade.checkIpWhitelistedThenProcessUploadedFileContents(linesInSingleFile, randomIpAddress);

        // then
        verify(ipApiService).httpRetrieveAndValidateIpIsWhitelisted(randomIpAddress);
        verify(ipApiService).incomingHttpRequestDoesMatchBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(ipApiService).incomingHttpRequestDoesMatchBannedIpAddressList(ipApiResponse.getCountryCode());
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
        IpApiResponse ipApiResponse =
                IpApiResponse
                        .builder()
                        .countryCode("UK")
                        .org("AWS")
                        .as("Mr AWS boy")
                        .isp("My Mr AWS boy who is not allowed on this service")
                        .build();
        OutputFileServiceDto outputFileServiceDto =
                OutputFileServiceDto
                        .builder()
                        .transport("Driving My Car")
                        .topSpeed(154.67f)
                        .fullName("John Doe")
                        .build();
        when(ipApiService.httpRetrieveAndValidateIpIsWhitelisted(randomIpAddress)).thenReturn(ipApiResponse);
        when(ipApiService.incomingHttpRequestDoesMatchBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp())).thenReturn(false);
        when(ipApiService.incomingHttpRequestDoesMatchBannedIpAddressList(ipApiResponse.getCountryCode())).thenReturn(false);
        when(multipleLineProcessorService.handleAllLinesOfUploadedFile(linesInSingleFile, "UK", "My Mr AWS boy who is not allowed on this service")).thenReturn(Optional.of(List.of(outputFileServiceDto)));

        // when
        Either<String, Optional<List<OutputFileServiceDto>>> resultEither = csvFileProcessorFacade.checkIpWhitelistedThenProcessUploadedFileContents(linesInSingleFile, randomIpAddress);

        // then
        verify(ipApiService).httpRetrieveAndValidateIpIsWhitelisted(randomIpAddress);
        verify(ipApiService).incomingHttpRequestDoesMatchBannedDataCentreProviderList(ipApiResponse.getOrg(),ipApiResponse.getAs(),ipApiResponse.getIsp());
        verify(ipApiService).incomingHttpRequestDoesMatchBannedIpAddressList(ipApiResponse.getCountryCode());
        verify(multipleLineProcessorService).handleAllLinesOfUploadedFile(linesInSingleFile, "UK", "My Mr AWS boy who is not allowed on this service");
        assertThat(resultEither).isNotNull();
        assertThat(resultEither.isRight()).isTrue();
        Optional<List<OutputFileServiceDto>> outputFileServiceDtosOptional = resultEither.get();
        assertThat(outputFileServiceDtosOptional).isNotNull().isPresent();
        List<OutputFileServiceDto> outputFileServiceDtos = outputFileServiceDtosOptional.get();
        assertThat(outputFileServiceDtos).hasSize(1);
        assertThat(outputFileServiceDtos.stream().anyMatch(outputFileServiceDtoInner ->
                            outputFileServiceDtoInner.getTransport().equals("Driving My Car")
                            &&
                            outputFileServiceDtoInner.getFullName().equals("John Doe")
                            &&
                            outputFileServiceDtoInner.getTopSpeed().equals(154.67f))).isTrue();
    }

}
