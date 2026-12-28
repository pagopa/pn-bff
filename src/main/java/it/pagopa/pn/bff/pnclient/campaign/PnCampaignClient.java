package it.pagopa.pn.bff.pnclient.campaign;

import it.pagopa.pn.bff.generated.openapi.msclient.campaign.api.CampaignApi;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Campaign;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.CampaignSearchResponseV1;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign_web.api.CampaignStatisticsApi;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign_web.model.CampaignStatisticsResponse;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@CustomLog
@RequiredArgsConstructor
public class PnCampaignClient {

    private final CampaignApi campaignApi;
    private final CampaignStatisticsApi campaignStatisticsApi;

    public Mono<CampaignSearchResponseV1> listCampaigns(
            String cxId,
            Integer size,
            String nextPagesKey
    ) {
        return campaignApi.listCampaignsV1(
                cxId,
                size,
                nextPagesKey,
                null
        );
    }

    public Mono<Campaign> getCampaignDetail(String campaignId, String cxId) {
        return campaignApi.getCampaignV1(cxId, campaignId);
    }

    public Mono<CampaignStatisticsResponse> getCampaignStatistics(String campaignId, String cxId) {
        return campaignStatisticsApi.getCampaignStatistics(cxId, campaignId);
    }
}
