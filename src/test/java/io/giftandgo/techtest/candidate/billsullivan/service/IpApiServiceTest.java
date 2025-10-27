package io.giftandgo.techtest.candidate.billsullivan.service;

import io.giftandgo.techtest.candidate.billsullivan.client.IpApiClientImpl;
import io.giftandgo.techtest.candidate.billsullivan.client.exceptions.MyAppR4jException;
import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class IpApiServiceTest {

    private static final String VALID_AND_WELL_FORMED_IP_ADDRESS = "86.154.60.78";
    private static final String INVALID_IP_ADDRESS = "86.154.6x0.78333";

    @Mock
    private IpApiClientImpl ipApiClient;

    private IpApiServiceInterface ipApiService;

    @BeforeEach
    public void setup() {
        this.ipApiService = new IpApiServiceImpl(ipApiClient, List.of("ES","CN","US"), List.of("AWS","GCP","Azure"));
    }

    @Test
    void retrieveMetadataForIpWhitelisting_Successful() {
        // given
        IpApiResponse ipApiResponseWireMock = populateIpApiResponse.get();
//        IpApiResponse ipApiResponseWireMock =
//                IpApiResponse
//                        .builder()
//                        .status("success")
//                        .hosting(false)
//                        .isp("AWWS")
//                        .as("AWWS")
//                        .org("AWWS")
//                        .countryCode("GB")
//                        .build();

        when(ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenReturn(ipApiResponseWireMock);

        // when
        IpApiResponse ipApiServiceResponse = ipApiService.retrieveThenValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS);

        assertThat(ipApiServiceResponse.getStatus()).isEqualTo("success");
        assertThat(ipApiServiceResponse.getCountryCode()).isEqualTo("GB");
        assertThat(ipApiServiceResponse.getHosting()).isEqualTo(false);
        assertThat(ipApiServiceResponse.getMessage()).isNull();
        assertThat(ipApiServiceResponse.getIsp()).isEqualTo("AWWS");
        assertThat(ipApiServiceResponse.getOrg()).isEqualTo("AWWS");
        assertThat(ipApiServiceResponse.getAs()).isEqualTo("AWWS");
        verify(ipApiClient).validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToInvalidIpAddressFormat() {
        // given
//        IpApiResponse ipApiResponseWireMock =
//                IpApiResponse
//                        .builder()
//                        .status("success")
//                        .hosting(false)
//                        .isp("AWWS")
//                        .as("AWWS")
//                        .org("AWWS")
//                        .countryCode("GB")
//                        .build();

        when(ipApiClient.validateForWhitelistedIpAddress(INVALID_IP_ADDRESS)).thenThrow(new MyAppR4jException("Ip Address Provided was invalid format"));
        // when
        assertThatThrownBy(() -> ipApiService.retrieveThenValidateIpIsWhitelisted(INVALID_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("Ip Address Provided was invalid format");
        verify(ipApiClient).validateForWhitelistedIpAddress(INVALID_IP_ADDRESS);
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToNullIpAddress() {
        // given
//        IpApiResponse ipApiResponseWireMock =
//                IpApiResponse
//                        .builder()
//                        .status("success")
//                        .hosting(false)
//                        .isp("AWWS")
//                        .as("AWWS")
//                        .org("AWWS")
//                        .countryCode("GB")
//                        .build();

        when(ipApiClient.validateForWhitelistedIpAddress(null)).thenThrow(new MyAppR4jException("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+null));
        // when
        assertThatThrownBy(() -> ipApiService.retrieveThenValidateIpIsWhitelisted(null)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+null);
        verify(ipApiClient).validateForWhitelistedIpAddress(null);
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToEmptyStringIpAddress() {
        // given
//        IpApiResponse ipApiResponseWireMock =
//                IpApiResponse
//                        .builder()
//                        .status("success")
//                        .hosting(false)
//                        .isp("AWWS")
//                        .as("AWWS")
//                        .org("AWWS")
//                        .countryCode("GB")
//                        .build();

        when(ipApiClient.validateForWhitelistedIpAddress("")).thenThrow(new MyAppR4jException("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+""));
        // when
        assertThatThrownBy(() -> ipApiService.retrieveThenValidateIpIsWhitelisted("")).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+"");
        verify(ipApiClient).validateForWhitelistedIpAddress("");
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailDueToBlankStringIpAddress() {
        // given
//        IpApiResponse ipApiResponseWireMock =
//                IpApiResponse
//                        .builder()
//                        .status("success")
//                        .hosting(false)
//                        .isp("AWWS")
//                        .as("AWWS")
//                        .org("AWWS")
//                        .countryCode("GB")
//                        .build();

        when(ipApiClient.validateForWhitelistedIpAddress("    ")).thenThrow(new MyAppR4jException("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+""));

        // when
        assertThatThrownBy(() -> ipApiService.retrieveThenValidateIpIsWhitelisted("    ")).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+"");
        verify(ipApiClient).validateForWhitelistedIpAddress("    ");
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToReturnedJsonInvalidFormat() {
        // given
//        IpApiResponse ipApiResponseWireMock =
//                IpApiResponse
//                        .builder()
//                        .status("success")
//                        .hosting(false)
//                        .isp("AWWS")
//                        .as("AWWS")
//                        .org("AWWS")
//                        .countryCode("GB")
//                        .build();

        when(ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenThrow(new MyAppR4jException("IpApiClientImpl about response from the backend server had badly formed Json document"));

        // when
        assertThatThrownBy(() -> ipApiService.retrieveThenValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about response from the backend server had badly formed Json document");
        verify(ipApiClient).validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToServerReturns400() {
        // given
//        IpApiResponse ipApiResponseWireMock =
//                IpApiResponse
//                        .builder()
//                        .status("success")
//                        .hosting(false)
//                        .isp("AWWS")
//                        .as("AWWS")
//                        .org("AWWS")
//                        .countryCode("GB")
//                        .build();

        when(ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenThrow(new MyAppR4jException("IpApiClientImpl about response from the backend server had badly formed Json document"));

        // when
        assertThatThrownBy(() -> ipApiService.retrieveThenValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about response from the backend server had badly formed Json document");
        verify(ipApiClient).validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToServerReturns401() {
        // given
//        IpApiResponse ipApiResponseWireMock =
//                IpApiResponse
//                        .builder()
//                        .status("success")
//                        .hosting(false)
//                        .isp("AWWS")
//                        .as("AWWS")
//                        .org("AWWS")
//                        .countryCode("GB")
//                        .build();

        when(ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenThrow(new MyAppR4jException("IpApiClientImpl about response from the backend server had badly formed Json document"));

        // when
        assertThatThrownBy(() -> ipApiService.retrieveThenValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about response from the backend server had badly formed Json document");
        verify(ipApiClient).validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToServerReturns403() {
        // given
//        IpApiResponse ipApiResponseWireMock =
//                IpApiResponse
//                        .builder()
//                        .status("success")
//                        .hosting(false)
//                        .isp("AWWS")
//                        .as("AWWS")
//                        .org("AWWS")
//                        .countryCode("GB")
//                        .build();

        when(ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenThrow(new MyAppR4jException("IpApiClientImpl about response from the backend server had badly formed Json document"));

        // when
        assertThatThrownBy(() -> ipApiService.retrieveThenValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about response from the backend server had badly formed Json document");
        verify(ipApiClient).validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToServerReturns404() {
        // given
//        IpApiResponse ipApiResponseWireMock =
//                IpApiResponse
//                        .builder()
//                        .status("success")
//                        .hosting(false)
//                        .isp("AWWS")
//                        .as("AWWS")
//                        .org("AWWS")
//                        .countryCode("GB")
//                        .build();

        when(ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenThrow(new MyAppR4jException("IpApiClientImpl about response from the backend server had badly formed Json document"));

        // when
        assertThatThrownBy(() -> ipApiService.retrieveThenValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about response from the backend server had badly formed Json document");
        verify(ipApiClient).validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }

    @Test
    void retrieveMetadataForIpWhitelisting_FailedDueToServerReturns500() {
        // given
//        IpApiResponse ipApiResponseWireMock =
//                IpApiResponse
//                        .builder()
//                        .status("success")
//                        .hosting(false)
//                        .isp("AWWS")
//                        .as("AWWS")
//                        .org("AWWS")
//                        .countryCode("GB")
//                        .build();

        when(ipApiClient.validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenThrow(new MyAppR4jException("IpApiClientImpl about response from the backend server had badly formed Json document"));

        // when
        assertThatThrownBy(() -> ipApiService.retrieveThenValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about response from the backend server had badly formed Json document");
        verify(ipApiClient).validateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }


    @Test
    void usaCountryCodeBanned() {
        // given
        String countryCodeToBeTested = "US";
        // when
        boolean result = ipApiService.incomingRequestMatchesBannedIpAddressList(countryCodeToBeTested);
        // then
        assertThat(result).isTrue();
    }

    @Test
    void chinaCountryCodeBanned() {
        // given
        String countryCodeToBeTested = "CN";
        // when
        boolean result = ipApiService.incomingRequestMatchesBannedIpAddressList(countryCodeToBeTested);
        // then
        assertThat(result).isTrue();
    }

    @Test
    void spainCountryCodeBanned() {
        // given
        String countryCodeToBeTested = "ES";
        // when
        boolean result = ipApiService.incomingRequestMatchesBannedIpAddressList(countryCodeToBeTested);
        // then
        assertThat(result).isTrue();
    }

    @Test
    void unitedKingdomCountryCodeNotBanned() {
        // given
        String countryCodeToBeTested = "UK";
        // when
        boolean result = ipApiService.incomingRequestMatchesBannedIpAddressList(countryCodeToBeTested);
        // then
        assertThat(result).isFalse();
    }

    @Test
    void greatBritainCountryCodeNotBanned() {
        // given
        String countryCodeToBeTested = "GB";
        // when
        boolean result = ipApiService.incomingRequestMatchesBannedIpAddressList(countryCodeToBeTested);
        // then
        assertThat(result).isFalse();
    }

    @Test
    void awsDataCentreProviderBanned() {
        // given
        String dataCentreProviderOrgToBeTested = "AWS";
        String dataCentreProviderAsToBeTested = "xz AWS xzy";
        String dataCentreProviderIspToBeTested = "xz AWS xzy Ltd";
        // when
        boolean result = ipApiService.incomingRequestMatchesBannedDataCentreProviderList(dataCentreProviderOrgToBeTested, dataCentreProviderAsToBeTested, dataCentreProviderIspToBeTested);
        // then
        assertThat(result).isTrue();
    }

    @Test
    void gcpDataCentreProviderBanned() {
        // given
        String dataCentreProviderOrgToBeTested = "GCP";
        String dataCentreProviderAsToBeTested = "xy GCPxy";
        String dataCentreProviderIspToBeTested = "xy GCP xy Ltd";
        // when
        boolean result = ipApiService.incomingRequestMatchesBannedDataCentreProviderList(dataCentreProviderOrgToBeTested, dataCentreProviderAsToBeTested, dataCentreProviderIspToBeTested);
        // then
        assertThat(result).isTrue();
    }

    @Test
    void azureDataCentreProviderBanned() {
        // given
        String dataCentreProviderOrgToBeTested = "Azure";
        String dataCentreProviderAsToBeTested = "xs Azure xyz";
        String dataCentreProviderIspToBeTested = "xs Azure xyz Ltd";
        // when
        boolean result = ipApiService.incomingRequestMatchesBannedDataCentreProviderList(dataCentreProviderOrgToBeTested, dataCentreProviderAsToBeTested, dataCentreProviderIspToBeTested);
        // then
        assertThat(result).isTrue();
    }

    @Test
    void elfingtonDummyDataCentreProviderNotBanned() {
        // given
        String dataCentreProviderOrgToBeTested = "Elfington";
        String dataCentreProviderAsToBeTested = "xy Elfington xyz";
        String dataCentreProviderIspToBeTested = "xy Elfington xyz Ltd";
        // when
        boolean result = ipApiService.incomingRequestMatchesBannedDataCentreProviderList(dataCentreProviderOrgToBeTested, dataCentreProviderAsToBeTested, dataCentreProviderIspToBeTested);
        // then
        assertThat(result).isFalse();
    }

    private final Supplier<IpApiResponse> populateIpApiResponse = () ->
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
