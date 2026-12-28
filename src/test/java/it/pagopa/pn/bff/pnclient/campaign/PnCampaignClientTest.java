package it.pagopa.pn.bff.pnclient.campaign;

import it.pagopa.pn.bff.generated.openapi.msclient.campaign.api.CampaignApi;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign_web.api.CampaignStatisticsApi;
import it.pagopa.pn.bff.mocks.CampaignMock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

@ContextConfiguration(classes = {PnCampaignClient.class})
@ExtendWith(SpringExtension.class)
class PnCampaignClientTest {

    private final CampaignMock campaignMock = new CampaignMock();

    @Autowired
    private PnCampaignClient pnCampaignClient;

    @MockBean(
            name = "it.pagopa.pn.bff.generated.openapi.msclient.campaign.api.CampaignApi"
    )
    private CampaignApi campaignApi;
    @MockBean(
            name = "it.pagopa.pn.bff.generated.openapi.msclient.campaign_web.api.CampaignStatisticsApi"
    )
    private CampaignStatisticsApi campaignStatisticsApi;

    @Test
    void listCampaigns() {
        when(campaignApi.listCampaignsV1(
                Mockito.eq(CampaignMock.SENDER_ID),
                Mockito.eq(10),
                Mockito.eq("next-page-key"),
                Mockito.isNull()
        )).thenReturn(
                Mono.just(campaignMock.getCampaignSearchResponseMock())
        );

        StepVerifier.create(
                        pnCampaignClient.listCampaigns(
                                CampaignMock.SENDER_ID,
                                10,
                                "next-page-key"
                        )
                )
                .expectNext(campaignMock.getCampaignSearchResponseMock())
                .verifyComplete();
    }

    @Test
    void listCampaignsError() {
        when(campaignApi.listCampaignsV1(
                Mockito.eq(CampaignMock.SENDER_ID),
                Mockito.eq(10),
                Mockito.eq("next-page-key"),
                Mockito.isNull()
        )).thenReturn(
                Mono.error(
                        new WebClientResponseException(
                                404,
                                "Not Found",
                                null,
                                null,
                                null
                        )
                )
        );

        StepVerifier.create(
                        pnCampaignClient.listCampaigns(
                                CampaignMock.SENDER_ID,
                                10,
                                "next-page-key"
                        )
                )
                .expectError(WebClientResponseException.class)
                .verify();
    }

    @Test
    void getCampaignDetail() {
        when(campaignApi.getCampaignV1(
                Mockito.eq(CampaignMock.SENDER_ID),
                Mockito.eq(CampaignMock.CAMPAIGN_ID)
        )).thenReturn(
                Mono.just(campaignMock.getCampaignDetailMock())
        );

        StepVerifier.create(
                        pnCampaignClient.getCampaignDetail(
                                CampaignMock.CAMPAIGN_ID,
                                CampaignMock.SENDER_ID
                        )
                )
                .expectNext(campaignMock.getCampaignDetailMock())
                .verifyComplete();
    }

    @Test
    void getCampaignDetailError() {
        when(campaignApi.getCampaignV1(
                Mockito.eq(CampaignMock.SENDER_ID),
                Mockito.eq(CampaignMock.CAMPAIGN_ID)
        )).thenReturn(
                Mono.error(
                        new WebClientResponseException(
                                404,
                                "Not Found",
                                null,
                                null,
                                null
                        )
                )
        );

        StepVerifier.create(
                        pnCampaignClient.getCampaignDetail(
                                CampaignMock.CAMPAIGN_ID,
                                CampaignMock.SENDER_ID
                        )
                )
                .expectError(WebClientResponseException.class)
                .verify();
    }

    @Test
    void listCampaignsWithoutNextPagesKey() {
        when(campaignApi.listCampaignsV1(
                Mockito.eq(CampaignMock.SENDER_ID),
                Mockito.eq(10),
                Mockito.isNull(),
                Mockito.isNull()
        )).thenReturn(
                Mono.just(campaignMock.getCampaignSearchResponseMock())
        );

        StepVerifier.create(
                        pnCampaignClient.listCampaigns(
                                CampaignMock.SENDER_ID,
                                10,
                                null
                        )
                )
                .expectNext(campaignMock.getCampaignSearchResponseMock())
                .verifyComplete();
    }

    @Test
    void listCampaignsForbidden() {
        when(campaignApi.listCampaignsV1(
                Mockito.eq(CampaignMock.SENDER_ID),
                Mockito.eq(10),
                Mockito.eq("next-page-key"),
                Mockito.isNull()
        )).thenReturn(
                Mono.error(
                        new WebClientResponseException(
                                403,
                                "Forbidden",
                                null,
                                null,
                                null
                        )
                )
        );

        StepVerifier.create(
                        pnCampaignClient.listCampaigns(
                                CampaignMock.SENDER_ID,
                                10,
                                "next-page-key"
                        )
                )
                .expectErrorMatches(error ->
                        error instanceof WebClientResponseException
                                && ((WebClientResponseException) error)
                                .getStatusCode().value() == 403
                )
                .verify();
    }

    @Test
    void getCampaignDetailForbidden() {
        when(campaignApi.getCampaignV1(
                Mockito.eq(CampaignMock.SENDER_ID),
                Mockito.eq(CampaignMock.CAMPAIGN_ID)
        )).thenReturn(
                Mono.error(
                        new WebClientResponseException(
                                403,
                                "Forbidden",
                                null,
                                null,
                                null
                        )
                )
        );

        StepVerifier.create(
                        pnCampaignClient.getCampaignDetail(
                                CampaignMock.CAMPAIGN_ID,
                                CampaignMock.SENDER_ID
                        )
                )
                .expectErrorMatches(error ->
                        error instanceof WebClientResponseException
                                && ((WebClientResponseException) error)
                                .getStatusCode().value() == 403
                )
                .verify();
    }

    @Test
    void getCampaignStatistics() {
        when(campaignStatisticsApi.getCampaignStatistics(
                Mockito.eq(CampaignMock.SENDER_ID),
                Mockito.eq(CampaignMock.CAMPAIGN_ID)
        )).thenReturn(
                Mono.just(campaignMock.getCampaignStatisticsResponseMock())
        );

        StepVerifier.create(
                        pnCampaignClient.getCampaignStatistics(
                                CampaignMock.CAMPAIGN_ID,
                                CampaignMock.SENDER_ID
                        )
                )
                .expectNext(campaignMock.getCampaignStatisticsResponseMock())
                .verifyComplete();
    }

    @Test
    void getCampaignStatisticsError() {
        when(campaignStatisticsApi.getCampaignStatistics(
                Mockito.eq(CampaignMock.SENDER_ID),
                Mockito.eq(CampaignMock.CAMPAIGN_ID)
        )).thenReturn(
                Mono.error(
                        new WebClientResponseException(
                                404,
                                "Not Found",
                                null,
                                null,
                                null
                        )
                )
        );

        StepVerifier.create(
                        pnCampaignClient.getCampaignStatistics(
                                CampaignMock.CAMPAIGN_ID,
                                CampaignMock.SENDER_ID
                        )
                )
                .expectErrorMatches(error ->
                        error instanceof WebClientResponseException exception
                                && exception.getStatusCode().value() == 404
                )
                .verify();
    }
}