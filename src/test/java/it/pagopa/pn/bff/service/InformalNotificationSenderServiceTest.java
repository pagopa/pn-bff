package it.pagopa.pn.bff.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pagopa.pn.bff.exceptions.PnBffException;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Campaign;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.CampaignSearchResponseV1;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.ChannelType;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.DesiredFeedbackType;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.RecipientType;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Workflow;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.WorkflowStep;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign_web.model.CampaignStatisticsResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.FullInformalNotificationRecipientV1;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.FullSentInformalNotificationV1;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.NotificationAttachmentDownloadMetadataResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_web.model.InformalNotificationSearchResponse;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.*;
import it.pagopa.pn.bff.mappers.notifications.CampaignMapper;
import it.pagopa.pn.bff.mappers.notifications.InformalNotificationSentMapper;
import it.pagopa.pn.bff.mappers.notifications.InformalNotificationTimelineMapper;
import it.pagopa.pn.bff.mappers.notifications.NotificationDownloadDocumentMapper;
import it.pagopa.pn.bff.mocks.CampaignMock;
import it.pagopa.pn.bff.mocks.InformalNotificationSearchMock;
import it.pagopa.pn.bff.mocks.InformalSentNotificationDetailMock;
import it.pagopa.pn.bff.mocks.NotificationDownloadDocumentMock;
import it.pagopa.pn.bff.mocks.UserMock;
import it.pagopa.pn.bff.pnclient.campaign.PnCampaignClient;
import it.pagopa.pn.bff.pnclient.delivery.PnDeliveryClientPAImpl;
import it.pagopa.pn.bff.utils.PnBffExceptionUtility;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.mockito.Mockito;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class InformalNotificationSenderServiceTest {

    private static PnDeliveryClientPAImpl pnDeliveryClient;
    private static PnCampaignClient pnCampaignClient;
    private static PnBffExceptionUtility pnBffExceptionUtility;

    private final CampaignMock campaignMock = new CampaignMock();
    private final InformalNotificationSearchMock informalNotificationSearchMock = new InformalNotificationSearchMock();
    private final InformalSentNotificationDetailMock informalSentNotificationDetailMock = new InformalSentNotificationDetailMock();
    private final NotificationDownloadDocumentMock documentMock = new NotificationDownloadDocumentMock();

    private InformalNotificationSenderService informalNotificationSenderService;

    @BeforeAll
    void setup() {
        pnDeliveryClient = mock(PnDeliveryClientPAImpl.class);
        pnCampaignClient = mock(PnCampaignClient.class);
        pnBffExceptionUtility = new PnBffExceptionUtility(new ObjectMapper());

        informalNotificationSenderService =
                new InformalNotificationSenderService(
                        pnDeliveryClient,
                        pnCampaignClient,
                        pnBffExceptionUtility
                );
    }

    @Test
    void getListCampaigns() {
        CampaignSearchResponseV1 campaignSearchResponse =
                campaignMock.getCampaignSearchResponseMock();

        when(pnCampaignClient.listCampaigns(
                Mockito.anyString(),
                Mockito.anyInt(),
                Mockito.anyString()
        )).thenReturn(Mono.just(campaignSearchResponse));

        BffCampaignSearchResponseV1 expected =
                CampaignMapper.modelMapper.toBffCampaignSearchResponse(
                        campaignSearchResponse
                );

        Mono<BffCampaignSearchResponseV1> result =
                informalNotificationSenderService.getListCampaigns(
                        CampaignMock.SENDER_ID,
                        10,
                        "next-page-key"
                );

        StepVerifier.create(result)
                .expectNext(expected)
                .verifyComplete();
    }

    @Test
    void getListCampaignsError() {
        when(pnCampaignClient.listCampaigns(
                Mockito.anyString(),
                Mockito.anyInt(),
                Mockito.nullable(String.class)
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

        Mono<BffCampaignSearchResponseV1> result =
                informalNotificationSenderService.getListCampaigns(
                        CampaignMock.SENDER_ID,
                        10,
                        null
                );

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof PnBffException
                                && ((PnBffException) throwable)
                                .getProblem()
                                .getStatus() == 404
                )
                .verify();
    }

    @Test
    void getCampaignDetail() {
        Campaign campaignDetailResponse = campaignMock.getCampaignDetailMock();

        when(pnCampaignClient.getCampaignDetail(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(Mono.just(campaignDetailResponse));

        BffCampaignDetailResponseV1 expected = CampaignMapper.modelMapper.mapCampaignDetail(campaignDetailResponse);

        Mono<BffCampaignDetailResponseV1> result =
                informalNotificationSenderService.getCampaignDetail(
                        CampaignMock.CAMPAIGN_ID,
                        CampaignMock.SENDER_ID
                );

        StepVerifier.create(result)
                .expectNext(expected)
                .verifyComplete();
    }

    @Test
    void getCampaignDetailError() {
        when(pnCampaignClient.getCampaignDetail(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(Mono.error(new WebClientResponseException(404, "Not Found", null, null, null)));

        Mono<BffCampaignDetailResponseV1> result =
                informalNotificationSenderService.getCampaignDetail(
                        CampaignMock.CAMPAIGN_ID,
                        CampaignMock.SENDER_ID
                );

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof PnBffException
                                && ((PnBffException) throwable)
                                .getProblem()
                                .getStatus() == 404
                )
                .verify();
    }

    @Test
    void getListCampaignsForbidden() {
        when(pnCampaignClient.listCampaigns(
                Mockito.anyString(),
                Mockito.anyInt(),
                Mockito.nullable(String.class)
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

        Mono<BffCampaignSearchResponseV1> result =
                informalNotificationSenderService.getListCampaigns(
                        CampaignMock.SENDER_ID,
                        10,
                        null
                );

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof PnBffException
                                && ((PnBffException) throwable)
                                .getProblem()
                                .getStatus() == 403
                )
                .verify();
    }

    @Test
    void getCampaignDetailForbidden() {
        when(pnCampaignClient.getCampaignDetail(
                Mockito.anyString(),
                Mockito.anyString()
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

        Mono<BffCampaignDetailResponseV1> result =
                informalNotificationSenderService.getCampaignDetail(
                        CampaignMock.CAMPAIGN_ID,
                        CampaignMock.SENDER_ID
                );

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof PnBffException
                                && ((PnBffException) throwable)
                                .getProblem()
                                .getStatus() == 403
                )
                .verify();
    }

    @Test
    void getCampaignStatistics() {
        CampaignStatisticsResponse campaignStatisticsResponse =
                campaignMock.getCampaignStatisticsResponseMock();

        when(pnCampaignClient.getCampaignStatistics(
                Mockito.eq(CampaignMock.CAMPAIGN_ID),
                Mockito.eq(CampaignMock.SENDER_ID)
        )).thenReturn(Mono.just(campaignStatisticsResponse));

        BffCampaignStatisticsResponseV1 expected =
                CampaignMapper.modelMapper.mapCampaignStatistics(
                        campaignStatisticsResponse
                );

        Mono<BffCampaignStatisticsResponseV1> result =
                informalNotificationSenderService.getCampaignStatistics(
                        CampaignMock.CAMPAIGN_ID,
                        CampaignMock.SENDER_ID
                );

        StepVerifier.create(result)
                .expectNext(expected)
                .verifyComplete();
    }

    @Test
    void getCampaignStatisticsError() {
        when(pnCampaignClient.getCampaignStatistics(
                Mockito.eq(CampaignMock.CAMPAIGN_ID),
                Mockito.eq(CampaignMock.SENDER_ID)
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

        Mono<BffCampaignStatisticsResponseV1> result =
                informalNotificationSenderService.getCampaignStatistics(
                        CampaignMock.CAMPAIGN_ID,
                        CampaignMock.SENDER_ID
                );

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof PnBffException exception
                                && exception.getProblem().getStatus() == 404
                )
                .verify();
    }

    @Test
    void searchInformalSentNotifications() {
        InformalNotificationSearchResponse informalNotificationSearchResponse =
                informalNotificationSearchMock.getInformalNotificationSearchResponseMock();

        when(pnDeliveryClient.searchInformalSentNotifications(
                Mockito.anyString(),
                Mockito.any(it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_web.model.CxTypeAuthFleet.class),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.any(OffsetDateTime.class),
                Mockito.any(OffsetDateTime.class),
                Mockito.anyList(),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyList(),
                Mockito.anyBoolean(),
                Mockito.anyBoolean(),
                Mockito.anyInt(),
                Mockito.anyString()
        )).thenReturn(Mono.just(informalNotificationSearchResponse));

        BffInformalSenderNotificationSearchResponse expected =
                CampaignMapper.modelMapper.toBffInformalSenderNotificationSearchResponse(
                        informalNotificationSearchResponse
                );

        Mono<BffInformalSenderNotificationSearchResponse> result =
                informalNotificationSenderService.searchInformalSentNotifications(
                        UserMock.PN_UID,
                        CxTypeAuthFleet.PA,
                        UserMock.PN_CX_ID,
                        CampaignMock.CAMPAIGN_ID,
                        OffsetDateTime.parse(InformalNotificationSearchMock.START_DATE),
                        OffsetDateTime.parse(InformalNotificationSearchMock.END_DATE),
                        UserMock.PN_CX_GROUPS,
                        InformalNotificationSearchMock.RECIPIENT_ID,
                        InformalNotificationSearchMock.IUN_MATCH,
                        List.of(InformalNotificationSearchMock.STATUS),
                        true,
                        true,
                        InformalNotificationSearchMock.SIZE,
                        InformalNotificationSearchMock.NEXT_PAGES_KEY
                );

        StepVerifier.create(result)
                .expectNext(expected)
                .verifyComplete();
    }

    @Test
    void searchInformalSentNotificationsError() {
        when(pnDeliveryClient.searchInformalSentNotifications(
                Mockito.anyString(),
                Mockito.any(it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_web.model.CxTypeAuthFleet.class),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.any(OffsetDateTime.class),
                Mockito.any(OffsetDateTime.class),
                Mockito.anyList(),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyList(),
                Mockito.anyBoolean(),
                Mockito.anyBoolean(),
                Mockito.anyInt(),
                Mockito.anyString()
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

        Mono<BffInformalSenderNotificationSearchResponse> result =
                informalNotificationSenderService.searchInformalSentNotifications(
                        UserMock.PN_UID,
                        CxTypeAuthFleet.PA,
                        UserMock.PN_CX_ID,
                        CampaignMock.CAMPAIGN_ID,
                        OffsetDateTime.parse(InformalNotificationSearchMock.START_DATE),
                        OffsetDateTime.parse(InformalNotificationSearchMock.END_DATE),
                        UserMock.PN_CX_GROUPS,
                        InformalNotificationSearchMock.RECIPIENT_ID,
                        InformalNotificationSearchMock.IUN_MATCH,
                        List.of(InformalNotificationSearchMock.STATUS),
                        true,
                        true,
                        InformalNotificationSearchMock.SIZE,
                        InformalNotificationSearchMock.NEXT_PAGES_KEY
                );

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof PnBffException
                                && ((PnBffException) throwable)
                                .getProblem()
                                .getStatus() == 404
                )
                .verify();
    }

    @Test
    void getSentInformalNotification() {
        FullSentInformalNotificationV1 fullSentInformalNotification =
                informalSentNotificationDetailMock.getFullSentInformalNotificationMock();
        Campaign campaignDetail = campaignMock.getCampaignDetailMock();

        when(pnDeliveryClient.getSentInformalNotification(
                Mockito.anyString(),
                Mockito.any(it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.CxTypeAuthFleet.class),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyList()
        )).thenReturn(Mono.just(fullSentInformalNotification));

        when(pnCampaignClient.getCampaignDetail(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(Mono.just(campaignDetail));

        List<BffNotificationChannelType> expectedChannels = new ArrayList<>(
                CampaignMapper.modelMapper.mapCampaignDetail(campaignDetail).getChannels().stream()
                        .map(channel -> BffNotificationChannelType.valueOf(channel.name()))
                        .toList()
        );
        expectedChannels.add(BffNotificationChannelType.SEND);

        BffFullSentInformalNotificationV1 expected =
                InformalNotificationSentMapper.modelMapper.mapSentInformalNotificationDetail(
                        fullSentInformalNotification, expectedChannels);

        Mono<BffFullSentInformalNotificationV1> result =
                informalNotificationSenderService.getSentInformalNotification(
                        UserMock.PN_UID,
                        CxTypeAuthFleet.PA,
                        UserMock.PN_CX_ID,
                        InformalSentNotificationDetailMock.IUN,
                        UserMock.PN_CX_GROUPS
                );

        StepVerifier.create(result)
                .expectNext(expected)
                .verifyComplete();
    }

    @Test
    void getSentInformalNotificationFiltersChannelsByRecipientType() {
        Campaign campaignDetail = campaignMock.getCampaignDetailMock();

        Assertions.assertNotNull(campaignDetail.getWorkflow());
        Assertions.assertNotNull(campaignDetail.getWorkflow().getSteps());

        List<WorkflowStep> workflowSteps =
                new ArrayList<>(campaignDetail.getWorkflow().getSteps());

        workflowSteps.add(new WorkflowStep()
                .channel(ChannelType.PEC)
                .recipientType(Set.of(RecipientType.PG))
                .timeout("PT6M")
                .desiredFeedback(Set.of(DesiredFeedbackType.RECEIVED))
                .sensitiveContent(false));

        campaignDetail.getWorkflow().setSteps(workflowSteps);

        when(pnCampaignClient.getCampaignDetail(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(Mono.just(campaignDetail));

        assertSentInformalNotificationChannels(
                FullInformalNotificationRecipientV1.RecipientTypeEnum.PF,
                List.of(
                        BffNotificationChannelType.IO,
                        BffNotificationChannelType.EMAIL,
                        BffNotificationChannelType.SEND
                )
        );

        assertSentInformalNotificationChannels(
                FullInformalNotificationRecipientV1.RecipientTypeEnum.PG,
                List.of(
                        BffNotificationChannelType.EMAIL,
                        BffNotificationChannelType.PEC,
                        BffNotificationChannelType.SEND
                )
        );
    }

    @Test
    void getSentInformalNotificationWithNullWorkflow() {
        Campaign campaignDetail = campaignMock.getCampaignDetailMock();
        campaignDetail.setWorkflow(null);

        when(pnCampaignClient.getCampaignDetail(
                Mockito.anyString(),
                Mockito.anyString()
        )).thenReturn(Mono.just(campaignDetail));

        assertSentInformalNotificationChannels(
                FullInformalNotificationRecipientV1.RecipientTypeEnum.PF,
                List.of(BffNotificationChannelType.SEND)
        );
    }

    @Test
    void getSentInformalNotificationWithNullWorkflowSteps() {
        Campaign campaignDetail = campaignMock.getCampaignDetailMock();

        Workflow workflow = new Workflow();
        workflow.setSteps(null);
        campaignDetail.setWorkflow(workflow);

        when(pnCampaignClient.getCampaignDetail(
                Mockito.anyString(),
                Mockito.anyString()
        )).thenReturn(Mono.just(campaignDetail));

        assertSentInformalNotificationChannels(
                FullInformalNotificationRecipientV1.RecipientTypeEnum.PF,
                List.of(BffNotificationChannelType.SEND)
        );
    }

    private void assertSentInformalNotificationChannels(
            FullInformalNotificationRecipientV1.RecipientTypeEnum recipientType,
            List<BffNotificationChannelType> expectedChannels
    ) {
        FullSentInformalNotificationV1 fullSentInformalNotification =
                informalSentNotificationDetailMock.getFullSentInformalNotificationMock();
        fullSentInformalNotification.getRecipients().get(0).setRecipientType(recipientType);

        when(pnDeliveryClient.getSentInformalNotification(
                Mockito.anyString(),
                Mockito.any(it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.CxTypeAuthFleet.class),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyList()
        )).thenReturn(Mono.just(fullSentInformalNotification));

        Mono<BffFullSentInformalNotificationV1> result =
                informalNotificationSenderService.getSentInformalNotification(
                        UserMock.PN_UID,
                        CxTypeAuthFleet.PA,
                        UserMock.PN_CX_ID,
                        InformalSentNotificationDetailMock.IUN,
                        UserMock.PN_CX_GROUPS
                );

        StepVerifier.create(result)
                .assertNext(notification -> Assertions.assertEquals(
                        expectedChannels,
                        notification.getChannelsStatus().stream()
                                .map(BffChannelDeliveryStatusV1::getChannel)
                                .toList()
                ))
                .verifyComplete();
    }

    @Test
    void getSentInformalNotificationError() {
        when(pnDeliveryClient.getSentInformalNotification(
                Mockito.anyString(),
                Mockito.any(it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.CxTypeAuthFleet.class),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyList()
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

        Mono<BffFullSentInformalNotificationV1> result =
                informalNotificationSenderService.getSentInformalNotification(
                        UserMock.PN_UID,
                        CxTypeAuthFleet.PA,
                        UserMock.PN_CX_ID,
                        InformalSentNotificationDetailMock.IUN,
                        UserMock.PN_CX_GROUPS
                );

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof PnBffException
                                && ((PnBffException) throwable)
                                .getProblem()
                                .getStatus() == 404
                )
                .verify();
    }

    @Test
    void getSentInformalNotificationTimeline() {
        FullSentInformalNotificationV1 fullSentInformalNotification =
                informalSentNotificationDetailMock.getFullSentInformalNotificationMock();

        when(pnDeliveryClient.getSentInformalNotification(
                Mockito.anyString(),
                Mockito.any(it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.CxTypeAuthFleet.class),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyList()
        )).thenReturn(Mono.just(fullSentInformalNotification));

        BffFullSentInformalNotificationTimelineV1 expected =
                InformalNotificationTimelineMapper.modelMapper.mapSentInformalNotificationTimeline(
                        fullSentInformalNotification);

        Mono<BffFullSentInformalNotificationTimelineV1> result =
                informalNotificationSenderService.getSentInformalNotificationTimeline(
                        UserMock.PN_UID,
                        CxTypeAuthFleet.PA,
                        UserMock.PN_CX_ID,
                        InformalSentNotificationDetailMock.IUN,
                        UserMock.PN_CX_GROUPS
                );

        StepVerifier.create(result)
                .expectNext(expected)
                .verifyComplete();
    }

    @Test
    void getSentInformalNotificationTimelineError() {
        when(pnDeliveryClient.getSentInformalNotification(
                Mockito.anyString(),
                Mockito.any(it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.CxTypeAuthFleet.class),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyList()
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

        Mono<BffFullSentInformalNotificationTimelineV1> result =
                informalNotificationSenderService.getSentInformalNotificationTimeline(
                        UserMock.PN_UID,
                        CxTypeAuthFleet.PA,
                        UserMock.PN_CX_ID,
                        InformalSentNotificationDetailMock.IUN,
                        UserMock.PN_CX_GROUPS
                );

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof PnBffException
                                && ((PnBffException) throwable)
                                .getProblem()
                                .getStatus() == 404
                )
                .verify();
    }

    @Test
    void getSentInformalNotificationDocument() {
        NotificationAttachmentDownloadMetadataResponse document = documentMock.getSenderInformalAttachmentMock();

        when(pnDeliveryClient.getSentInformalNotificationDocument(
                Mockito.anyString(),
                Mockito.any(it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.CxTypeAuthFleet.class),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyInt(),
                Mockito.anyList()
        )).thenReturn(Mono.just(document));

        BffDocumentDownloadMetadataResponse expected =
                NotificationDownloadDocumentMapper.modelMapper.mapSentInformalAttachmentDownloadResponse(document);

        Mono<BffDocumentDownloadMetadataResponse> result =
                informalNotificationSenderService.getSentInformalNotificationDocument(
                        UserMock.PN_UID,
                        CxTypeAuthFleet.PA,
                        UserMock.PN_CX_ID,
                        InformalSentNotificationDetailMock.IUN,
                        0,
                        UserMock.PN_CX_GROUPS
                );

        StepVerifier.create(result)
                .expectNext(expected)
                .verifyComplete();
    }

    @Test
    void getSentInformalNotificationDocumentError() {
        when(pnDeliveryClient.getSentInformalNotificationDocument(
                Mockito.anyString(),
                Mockito.any(it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.CxTypeAuthFleet.class),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyInt(),
                Mockito.anyList()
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

        Mono<BffDocumentDownloadMetadataResponse> result =
                informalNotificationSenderService.getSentInformalNotificationDocument(
                        UserMock.PN_UID,
                        CxTypeAuthFleet.PA,
                        UserMock.PN_CX_ID,
                        InformalSentNotificationDetailMock.IUN,
                        0,
                        UserMock.PN_CX_GROUPS
                );

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof PnBffException
                                && ((PnBffException) throwable)
                                .getProblem()
                                .getStatus() == 404
                )
                .verify();
    }

    @Test
    void getSentInformalNotificationAttachment() {
        NotificationAttachmentDownloadMetadataResponse attachment = documentMock.getSenderInformalAttachmentMock();

        when(pnDeliveryClient.getSentInformalNotificationAttachment(
                Mockito.anyString(),
                Mockito.any(it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.CxTypeAuthFleet.class),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyInt(),
                Mockito.anyString(),
                Mockito.anyList(),
                Mockito.anyInt()
        )).thenReturn(Mono.just(attachment));

        BffDocumentDownloadMetadataResponse expected =
                NotificationDownloadDocumentMapper.modelMapper.mapSentInformalAttachmentDownloadResponse(attachment);

        Mono<BffDocumentDownloadMetadataResponse> result =
                informalNotificationSenderService.getSentInformalNotificationAttachment(
                        UserMock.PN_UID,
                        CxTypeAuthFleet.PA,
                        UserMock.PN_CX_ID,
                        InformalSentNotificationDetailMock.IUN,
                        0,
                        "PAGOPA",
                        UserMock.PN_CX_GROUPS,
                        0
                );

        StepVerifier.create(result)
                .expectNext(expected)
                .verifyComplete();
    }

    @Test
    void getSentInformalNotificationAttachmentError() {
        when(pnDeliveryClient.getSentInformalNotificationAttachment(
                Mockito.anyString(),
                Mockito.any(it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.CxTypeAuthFleet.class),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyInt(),
                Mockito.anyString(),
                Mockito.anyList(),
                Mockito.anyInt()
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

        Mono<BffDocumentDownloadMetadataResponse> result =
                informalNotificationSenderService.getSentInformalNotificationAttachment(
                        UserMock.PN_UID,
                        CxTypeAuthFleet.PA,
                        UserMock.PN_CX_ID,
                        InformalSentNotificationDetailMock.IUN,
                        0,
                        "PAGOPA",
                        UserMock.PN_CX_GROUPS,
                        0
                );

        StepVerifier.create(result)
                .expectErrorMatches(throwable ->
                        throwable instanceof PnBffException
                                && ((PnBffException) throwable)
                                .getProblem()
                                .getStatus() == 404
                )
                .verify();
    }
}