package io.giftandgo.techtest.candidate.billsullivan.service;

import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;

public interface IpApiServiceInterface {

    IpApiResponse retrieveThenValidateIpIsWhitelisted(String checkThisIpAddress);

    boolean incomingRequestMatchesBannedIpAddressList(String incomingRequestCountryCode);

    boolean incomingRequestMatchesBannedDataCentreProviderList(String incomingDataCentreProviderOrg, String incomingHttpDataCentreProviderAs, String incomingHttpDataCentreProviderIsp);
}
