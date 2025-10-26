package io.giftandgo.techtest.candidate.billsullivan.client;

import io.giftandgo.techtest.candidate.billsullivan.client.httpresponse.IpApiResponse;

public interface IpApiClient {
    IpApiResponse doValidateForWhitelistedIpAddress(String checkThisIpAddress) throws RuntimeException;
}
