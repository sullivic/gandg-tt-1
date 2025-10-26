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

    private IpApiService ipApiService;

    @BeforeEach
    public void setup() {
        this.ipApiService = new IpApiService(ipApiClient, List.of("ES","CN","US"), List.of("AWS","GCP","Azure"));
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckSuccessful() {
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

        when(ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenReturn(ipApiResponseWireMock);

        // when
        IpApiResponse ipApiServiceResponse = ipApiService.httpRetrieveAndValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS);

        assertThat(ipApiServiceResponse.getStatus()).isEqualTo("success");
        assertThat(ipApiServiceResponse.getCountryCode()).isEqualTo("GB");
        assertThat(ipApiServiceResponse.getHosting()).isEqualTo(false);
        assertThat(ipApiServiceResponse.getMessage()).isNull();
        assertThat(ipApiServiceResponse.getIsp()).isEqualTo("AWWS");
        assertThat(ipApiServiceResponse.getOrg()).isEqualTo("AWWS");
        assertThat(ipApiServiceResponse.getAs()).isEqualTo("AWWS");
        verify(ipApiClient).doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailDueToInvalidIpAddressFormat() {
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

        when(ipApiClient.doValidateForWhitelistedIpAddress(INVALID_IP_ADDRESS)).thenThrow(new MyAppR4jException("Ip Address Provided was invalid format"));
        // when
        assertThatThrownBy(() -> ipApiService.httpRetrieveAndValidateIpIsWhitelisted(INVALID_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("Ip Address Provided was invalid format");
        verify(ipApiClient).doValidateForWhitelistedIpAddress(INVALID_IP_ADDRESS);
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailDueToNullIpAddress() {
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

        when(ipApiClient.doValidateForWhitelistedIpAddress(null)).thenThrow(new MyAppR4jException("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+null));
        // when
        assertThatThrownBy(() -> ipApiService.httpRetrieveAndValidateIpIsWhitelisted(null)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+null);
        verify(ipApiClient).doValidateForWhitelistedIpAddress(null);
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailDueToEmptyStringIpAddress() {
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

        when(ipApiClient.doValidateForWhitelistedIpAddress("")).thenThrow(new MyAppR4jException("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+""));
        // when
        assertThatThrownBy(() -> ipApiService.httpRetrieveAndValidateIpIsWhitelisted("")).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+"");
        verify(ipApiClient).doValidateForWhitelistedIpAddress("");
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailDueToBlankStringIpAddress() {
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

        when(ipApiClient.doValidateForWhitelistedIpAddress("    ")).thenThrow(new MyAppR4jException("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+""));

        // when
        assertThatThrownBy(() -> ipApiService.httpRetrieveAndValidateIpIsWhitelisted("    ")).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about check check the incoming Ip-Address for whitelisting, failed due to incoming ip address is empty/null/blank, here is the raw value = "+"");
        verify(ipApiClient).doValidateForWhitelistedIpAddress("    ");
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailedDueToReturnedJsonInvalidFormat() {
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

        when(ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenThrow(new MyAppR4jException("IpApiClientImpl about response from the backend server had badly formed Json document"));

        // when
        assertThatThrownBy(() -> ipApiService.httpRetrieveAndValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about response from the backend server had badly formed Json document");
        verify(ipApiClient).doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailedDueToServerReturns400() {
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

        when(ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenThrow(new MyAppR4jException("IpApiClientImpl about response from the backend server had badly formed Json document"));

        // when
        assertThatThrownBy(() -> ipApiService.httpRetrieveAndValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about response from the backend server had badly formed Json document");
        verify(ipApiClient).doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailedDueToServerReturns401() {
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

        when(ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenThrow(new MyAppR4jException("IpApiClientImpl about response from the backend server had badly formed Json document"));

        // when
        assertThatThrownBy(() -> ipApiService.httpRetrieveAndValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about response from the backend server had badly formed Json document");
        verify(ipApiClient).doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailedDueToServerReturns403() {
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

        when(ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenThrow(new MyAppR4jException("IpApiClientImpl about response from the backend server had badly formed Json document"));

        // when
        assertThatThrownBy(() -> ipApiService.httpRetrieveAndValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about response from the backend server had badly formed Json document");
        verify(ipApiClient).doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailedDueToServerReturns404() {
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

        when(ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenThrow(new MyAppR4jException("IpApiClientImpl about response from the backend server had badly formed Json document"));

        // when
        assertThatThrownBy(() -> ipApiService.httpRetrieveAndValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about response from the backend server had badly formed Json document");
        verify(ipApiClient).doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }

    @Test
    void testRetrieveMetadataForIpWhitelistingCheckFailedDueToServerReturns500() {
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

        when(ipApiClient.doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS)).thenThrow(new MyAppR4jException("IpApiClientImpl about response from the backend server had badly formed Json document"));

        // when
        assertThatThrownBy(() -> ipApiService.httpRetrieveAndValidateIpIsWhitelisted(VALID_AND_WELL_FORMED_IP_ADDRESS)).isInstanceOf(MyAppR4jException.class).hasMessage("IpApiClientImpl about response from the backend server had badly formed Json document");
        verify(ipApiClient).doValidateForWhitelistedIpAddress(VALID_AND_WELL_FORMED_IP_ADDRESS);
    }


    @Test
    void testUsaCountryCodeBanned() {
        // given
        String countryCodeToBeTested = "US";
        // when
        boolean result = ipApiService.incomingHttpRequestDoesMatchBannedIpAddressList(countryCodeToBeTested);
        // then
        assertThat(result).isTrue();
    }

    @Test
    void testChinaCountryCodeBanned() {
        // given
        String countryCodeToBeTested = "CN";
        // when
        boolean result = ipApiService.incomingHttpRequestDoesMatchBannedIpAddressList(countryCodeToBeTested);
        // then
        assertThat(result).isTrue();
    }

    @Test
    void testSpainCountryCodeBanned() {
        // given
        String countryCodeToBeTested = "ES";
        // when
        boolean result = ipApiService.incomingHttpRequestDoesMatchBannedIpAddressList(countryCodeToBeTested);
        // then
        assertThat(result).isTrue();
    }

    @Test
    void testUnitedKingdomCountryCodeNotBanned() {
        // given
        String countryCodeToBeTested = "UK";
        // when
        boolean result = ipApiService.incomingHttpRequestDoesMatchBannedIpAddressList(countryCodeToBeTested);
        // then
        assertThat(result).isFalse();
    }

    @Test
    void testGreatBritainCountryCodeNotBanned() {
        // given
        String countryCodeToBeTested = "GB";
        // when
        boolean result = ipApiService.incomingHttpRequestDoesMatchBannedIpAddressList(countryCodeToBeTested);
        // then
        assertThat(result).isFalse();
    }

    @Test
    void testAwsDataCentreProviderBanned() {
        // given
        String dataCentreProviderOrgToBeTested = "AWS";
        String dataCentreProviderAsToBeTested = "xz AWS xzy";
        String dataCentreProviderIspToBeTested = "xz AWS xzy Ltd";
        // when
        boolean result = ipApiService.incomingHttpRequestDoesMatchBannedDataCentreProviderList(dataCentreProviderOrgToBeTested, dataCentreProviderAsToBeTested, dataCentreProviderIspToBeTested);
        // then
        assertThat(result).isTrue();
    }

    @Test
    void testGcpDataCentreProviderBanned() {
        // given
        String dataCentreProviderOrgToBeTested = "GCP";
        String dataCentreProviderAsToBeTested = "xy GCPxy";
        String dataCentreProviderIspToBeTested = "xy GCP xy Ltd";
        // when
        boolean result = ipApiService.incomingHttpRequestDoesMatchBannedDataCentreProviderList(dataCentreProviderOrgToBeTested, dataCentreProviderAsToBeTested, dataCentreProviderIspToBeTested);
        // then
        assertThat(result).isTrue();
    }

    @Test
    void testAzureDataCentreProviderBanned() {
        // given
        String dataCentreProviderOrgToBeTested = "Azure";
        String dataCentreProviderAsToBeTested = "xs Azure xyz";
        String dataCentreProviderIspToBeTested = "xs Azure xyz Ltd";
        // when
        boolean result = ipApiService.incomingHttpRequestDoesMatchBannedDataCentreProviderList(dataCentreProviderOrgToBeTested, dataCentreProviderAsToBeTested, dataCentreProviderIspToBeTested);
        // then
        assertThat(result).isTrue();
    }

    @Test
    void testElfingtonDummyDataCentreProviderNotBanned() {
        // given
        String dataCentreProviderOrgToBeTested = "Elfington";
        String dataCentreProviderAsToBeTested = "xy Elfington xyz";
        String dataCentreProviderIspToBeTested = "xy Elfington xyz Ltd";
        // when
        boolean result = ipApiService.incomingHttpRequestDoesMatchBannedDataCentreProviderList(dataCentreProviderOrgToBeTested, dataCentreProviderAsToBeTested, dataCentreProviderIspToBeTested);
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
