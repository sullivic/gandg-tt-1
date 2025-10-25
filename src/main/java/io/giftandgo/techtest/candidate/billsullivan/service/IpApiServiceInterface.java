package io.giftandgo.techtest.candidate.billsullivan.service;

import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;

public interface IpApiServiceInterface {

    IpApiResponse httpRetrieveAndValidateIpIsWhitelisted(String checkThisIpAddress);

    boolean incomingHttpRequestDoesMatchBannedIpAddressList(String incomingHttpRequestCountryCode);

    boolean incomingHttpRequestDoesMatchBannedDataCentreProviderList(String incomingHttpDataCentreProviderOrg, String incomingHttpDataCentreProviderAs, String incomingHttpDataCentreProviderIsp);
}
