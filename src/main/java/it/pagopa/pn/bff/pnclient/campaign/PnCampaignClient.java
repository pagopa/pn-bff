package it.pagopa.pn.bff.pnclient.campaign;

import it.pagopa.pn.bff.generated.openapi.msclient.campaign.api.CampaignsApi;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.CampaignSearchResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Campaign;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@CustomLog
@RequiredArgsConstructor
public class PnCampaignClient {

    private final CampaignsApi campaignsApi;

    public Mono<CampaignSearchResponse> listCampaigns(
            UUID senderId,
            Integer size,
            String nextPagesKey
    ) {

        return campaignsApi.getCampaignsBySender(
                senderId,
                size,
                nextPagesKey
        );
    }

    public Mono<Campaign> getCampaignDetail(String campaignId, UUID senderId) {
        return campaignsApi.getCampaign(campaignId, senderId, null);
    }
}