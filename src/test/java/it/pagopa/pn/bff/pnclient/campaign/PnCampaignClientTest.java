package it.pagopa.pn.bff.pnclient.campaign;

import it.pagopa.pn.bff.generated.openapi.msclient.campaign.api.CampaignsApi;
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

import java.util.UUID;

import static org.mockito.Mockito.when;

@ContextConfiguration(classes = {PnCampaignClient.class})
@ExtendWith(SpringExtension.class)
class PnCampaignClientTest {

    private final CampaignMock campaignMock = new CampaignMock();

    @Autowired
    private PnCampaignClient pnCampaignClient;

    @MockBean(
            name = "it.pagopa.pn.bff.generated.openapi.msclient.campaign.api.CampaignsApi"
    )
    private CampaignsApi campaignsApi;

    @Test
    void listCampaigns() {
        when(campaignsApi.getCampaignsBySender(
                Mockito.eq(UUID.fromString(CampaignMock.SENDER_ID)),
                Mockito.eq(10),
                Mockito.eq("next-page-key")
        )).thenReturn(
                Mono.just(campaignMock.getCampaignSearchResponseMock())
        );

        StepVerifier.create(
                        pnCampaignClient.listCampaigns(
                                UUID.fromString(CampaignMock.SENDER_ID),
                                10,
                                "next-page-key"
                        )
                )
                .expectNext(campaignMock.getCampaignSearchResponseMock())
                .verifyComplete();
    }

    @Test
    void listCampaignsError() {
        when(campaignsApi.getCampaignsBySender(
                Mockito.eq(UUID.fromString(CampaignMock.SENDER_ID)),
                Mockito.eq(10),
                Mockito.eq("next-page-key")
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
                                UUID.fromString(CampaignMock.SENDER_ID),
                                10,
                                "next-page-key"
                        )
                )
                .expectError(WebClientResponseException.class)
                .verify();
    }

    @Test
    void getCampaignDetail() {
        when(campaignsApi.getCampaign(
                Mockito.eq(CampaignMock.CAMPAIGN_ID),
                Mockito.eq(UUID.fromString(CampaignMock.SENDER_ID)),
                Mockito.isNull()
        )).thenReturn(
                Mono.just(campaignMock.getCampaignDetailMock())
        );

        StepVerifier.create(
                        pnCampaignClient.getCampaignDetail(
                                CampaignMock.CAMPAIGN_ID,
                                UUID.fromString(CampaignMock.SENDER_ID)
                        )
                )
                .expectNext(campaignMock.getCampaignDetailMock())
                .verifyComplete();
    }

    @Test
    void getCampaignDetailError() {
        when(campaignsApi.getCampaign(
                Mockito.eq(CampaignMock.CAMPAIGN_ID),
                Mockito.eq(UUID.fromString(CampaignMock.SENDER_ID)),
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
                        pnCampaignClient.getCampaignDetail(
                                CampaignMock.CAMPAIGN_ID,
                                UUID.fromString(CampaignMock.SENDER_ID)
                        )
                )
                .expectError(WebClientResponseException.class)
                .verify();
    }

    @Test
    void listCampaignsWithoutNextPagesKey() {
        when(campaignsApi.getCampaignsBySender(
                Mockito.eq(UUID.fromString(CampaignMock.SENDER_ID)),
                Mockito.eq(10),
                Mockito.isNull()
        )).thenReturn(
                Mono.just(campaignMock.getCampaignSearchResponseMock())
        );

        StepVerifier.create(
                        pnCampaignClient.listCampaigns(
                                UUID.fromString(CampaignMock.SENDER_ID),
                                10,
                                null
                        )
                )
                .expectNext(campaignMock.getCampaignSearchResponseMock())
                .verifyComplete();
    }

}