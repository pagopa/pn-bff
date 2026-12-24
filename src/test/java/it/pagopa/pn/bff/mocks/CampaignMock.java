package it.pagopa.pn.bff.mocks;

import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.*;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign_web.model.*;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class CampaignMock {

    public static final String SENDER_ID = "5b994d4a-0fa8-47ac-9c7b-354f1d44a1ce";
    public static final String CAMPAIGN_ID = "campaign-1";

    public CampaignSearchResponseV1 getCampaignSearchResponseMock() {
        CampaignSummary campaignSummary = new CampaignSummary()
                .campaignId(CAMPAIGN_ID)
                .senderId(UUID.fromString(SENDER_ID))
                .title("First campaign")
                .pfChannels(List.of(ChannelType.IO, ChannelType.SMS))
                .pgChannels(List.of(ChannelType.PEC, ChannelType.ANALOG))
                .campaignStatus(CampaignStatus.IN_PROGRESS)
                .startDate(OffsetDateTime.parse("2026-02-01T00:00:00Z"))
                .endDate(OffsetDateTime.parse("2026-12-31T23:59:59Z"));

        return new CampaignSearchResponseV1()
                .resultsPage(List.of(campaignSummary))
                .moreResult(true)
                .nextPagesKey("next-page-key");
    }

    public Campaign getCampaignDetailMock() {
        return new Campaign()
                .campaignId(CAMPAIGN_ID)
                .senderId(UUID.fromString(SENDER_ID))
                .title("First campaign")
                .descriptionScope("Description of the campaign")
                .startDate(OffsetDateTime.parse("2026-02-01T00:00:00Z"))
                .endDate(OffsetDateTime.parse("2026-12-31T23:59:59Z"))
                .status(CampaignStatus.IN_PROGRESS)
                .senderContacts(List.of(
                        new Contact()
                                .email("test@test.it")
                ))
                .serviceId("service-id")
                .ioInfo(new IOInfo()
                        .serviceId("service-id")
                        .serviceName("SERVICE_NAME"))
                .taxonomyCode("taxonomy-code")
                .workflow(new Workflow()
                        .stopOnViewed(false)
                        .steps(List.of(
                                new WorkflowStep()
                                        .channel(ChannelType.IO)
                                        .recipientType(Set.of(RecipientType.PF))
                                        .timeout("PT24H")
                                        .desiredFeedback(Set.of(DesiredFeedbackType.READ))
                                        .sensitiveContent(false),
                                new WorkflowStep()
                                        .channel(ChannelType.EMAIL)
                                        .recipientType(Set.of(RecipientType.PF, RecipientType.PG))
                                        .timeout("PT48H")
                                        .desiredFeedback(Set.of(DesiredFeedbackType.RECEIVED))
                                        .sensitiveContent(false)
                        )));
    }

    public CampaignStatisticsResponse getCampaignStatisticsResponseMock() {
        return new CampaignStatisticsResponse()
                .campaignId(CAMPAIGN_ID)
                .lastCompletedTimestamp(
                        OffsetDateTime.parse("2026-06-08T19:13:00Z")
                )
                .stats(new CampaignStats()
                        .totalCount(10000)
                        .totalRefusedCount(100)
                        .sentOnChannelCount(8000)
                        .deliveredCount(6000)
                        .undeliverableCount(500)
                        .workflowDoneCount(6500)
                        .viewedCount(4500)
                        .paidCount(1000)
                        .sentOnChannel(new CampaignStatsSentOnChannel()
                                .digital(new CampaignStatsSentOnChannelDigital()
                                        .IO(5000)
                                        .EMAIL(2000)
                                        .PEC(1500)
                                        .SMS(500))
                                .analog(new CampaignStatsSentOnChannelAnalog()
                                        .RS(1000)))
                        .delivered(new CampaignStatsDelivered()
                                .IO(4000)
                                .EMAIL(1500)
                                .PEC(1000)
                                .SMS(300)
                                .ANALOG(700))
                        .viewed(new CampaignStatsViewed()
                                .IO(3000)
                                .SEND(1500)
                                .firstViewedCount(4000)));
    }
}