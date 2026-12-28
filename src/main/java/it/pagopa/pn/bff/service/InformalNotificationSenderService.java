package it.pagopa.pn.bff.service;

import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Campaign;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.CampaignSearchResponseV1;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.RecipientType;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign_web.model.CampaignStatisticsResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.FullSentInformalNotificationV1;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.NotificationAttachmentDownloadMetadataResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_web.model.InformalNotificationSearchResponse;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.*;
import it.pagopa.pn.bff.mappers.CxTypeMapper;
import it.pagopa.pn.bff.mappers.notifications.CampaignMapper;
import it.pagopa.pn.bff.mappers.notifications.InformalNotificationSentMapper;
import it.pagopa.pn.bff.mappers.notifications.InformalNotificationStatusMapper;
import it.pagopa.pn.bff.mappers.notifications.InformalNotificationTimelineMapper;
import it.pagopa.pn.bff.mappers.notifications.NotificationDownloadDocumentMapper;
import it.pagopa.pn.bff.pnclient.campaign.PnCampaignClient;
import it.pagopa.pn.bff.pnclient.delivery.PnDeliveryClientPAImpl;
import it.pagopa.pn.bff.utils.PnBffExceptionUtility;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InformalNotificationSenderService {

    private final PnDeliveryClientPAImpl pnDeliveryClient;
    private final PnCampaignClient pnCampaignClient;
    private final PnBffExceptionUtility pnBffExceptionUtility;

    /**
     * Get the campaigns list for a Public Administration.
     *
     * @param xPagopaPnCxId Public Administration id
     * @param size          Page size
     * @param nextPagesKey  Next page key
     * @return the paginated campaigns list
     */
    public Mono<BffCampaignSearchResponseV1> getListCampaigns(
            String xPagopaPnCxId,
            Integer size,
            String nextPagesKey
    ) {
        log.info("Get campaigns list - senderId: {}", xPagopaPnCxId);

        Mono<CampaignSearchResponseV1> campaigns = pnCampaignClient.listCampaigns(
                xPagopaPnCxId,
                size,
                nextPagesKey
        ).onErrorMap(
                WebClientResponseException.class,
                pnBffExceptionUtility::wrapException
        );

        return campaigns.map(
                CampaignMapper.modelMapper::toBffCampaignSearchResponse
        );
    }

    /**
     * Get the detail of a campaign
     *
     * @param campaignId    - The ID of the campaign
     * @param xPagopaPnCxId - Public Administration id
     * @return the details of the requested campaign
     */
    public Mono<BffCampaignDetailResponseV1> getCampaignDetail(
            String campaignId,
            String xPagopaPnCxId
    ) {
        log.info("Get campaign detail with ID: {}", campaignId);

        Mono<Campaign> campaignDetail = pnCampaignClient
                .getCampaignDetail(campaignId, xPagopaPnCxId)
                .onErrorMap(WebClientResponseException.class,
                        pnBffExceptionUtility::wrapException);

        return campaignDetail.map(CampaignMapper.modelMapper::mapCampaignDetail);
    }

    /**
     * Get the statistics of a campaign
     *
     * @param campaignId    - The ID of the campaign
     * @param xPagopaPnCxId - Public Administration id
     * @return the statistics of the requested campaign
     */
    public Mono<BffCampaignStatisticsResponseV1> getCampaignStatistics(
            String campaignId,
            String xPagopaPnCxId
    ) {
        log.info("Get campaign statistics with ID: {}", campaignId);

        Mono<CampaignStatisticsResponse> campaignStatistics = pnCampaignClient
                .getCampaignStatistics(campaignId, xPagopaPnCxId)
                .onErrorMap(WebClientResponseException.class,
                        pnBffExceptionUtility::wrapException);

        return campaignStatistics.map(CampaignMapper.modelMapper::mapCampaignStatistics);
    }

    /**
     * Search the sender's informal notifications of a campaign
     *
     * @param xPagopaPnUid      user id
     * @param xPagopaPnCxType   auth fleet cx type
     * @param xPagopaPnCxId     Public Administration id
     * @param campaignId        the ID of the campaign
     * @param startDate         search range start date
     * @param endDate           search range end date
     * @param xPagopaPnCxGroups user groups
     * @param recipientId       recipient id to filter by
     * @param iunMatch          IUN to filter by
     * @param status            informal notification status to filter by
     * @param viewed            viewed outcome to filter by
     * @param delivered         delivered outcome to filter by
     * @param size              page size
     * @param nextPagesKey      next page key
     * @return the paginated list of the campaign's sent informal notifications
     */
    public Mono<BffInformalSenderNotificationSearchResponse> searchInformalSentNotifications(
            String xPagopaPnUid,
            CxTypeAuthFleet xPagopaPnCxType,
            String xPagopaPnCxId,
            String campaignId,
            OffsetDateTime startDate,
            OffsetDateTime endDate,
            List<String> xPagopaPnCxGroups,
            String recipientId,
            String iunMatch,
            List<InformalNotificationStatusV1> status,
            Boolean viewed,
            Boolean delivered,
            Integer size,
            String nextPagesKey
    ) {
        log.info("Search Sent Informal Notifications: campaignId: {}, IUN: {}", campaignId, iunMatch);

        Mono<InformalNotificationSearchResponse> sentNotifications = pnDeliveryClient.searchInformalSentNotifications(
                xPagopaPnUid,
                CxTypeMapper.cxTypeMapper.convertDeliveryInformalPAWebCXType(xPagopaPnCxType),
                xPagopaPnCxId,
                campaignId,
                startDate,
                endDate,
                xPagopaPnCxGroups,
                recipientId,
                iunMatch,
                InformalNotificationStatusMapper.informalNotificationStatusMapper
                        .convertDeliveryInformalPAWebNotificationStatus(status),
                viewed,
                delivered,
                size,
                nextPagesKey
        ).onErrorMap(WebClientResponseException.class, pnBffExceptionUtility::wrapException);

        return sentNotifications.map(CampaignMapper.modelMapper::toBffInformalSenderNotificationSearchResponse);
    }

    /**
     * Retrieve the informal sent notification detail
     *
     * @param xPagopaPnUid      User Identifier
     * @param xPagopaPnCxType   Public Administration Type
     * @param xPagopaPnCxId     Public Administration id
     * @param iun               Informal Notification IUN
     * @param xPagopaPnCxGroups Public Administration Group id List
     * @return the detail of the informal notification
     */
    public Mono<BffFullSentInformalNotificationV1> getSentInformalNotification(
            String xPagopaPnUid,
            CxTypeAuthFleet xPagopaPnCxType,
            String xPagopaPnCxId,
            String iun,
            List<String> xPagopaPnCxGroups
    ) {
        log.info("Get sent informal notification detail - senderId: {} - iun: {}", xPagopaPnCxId, iun);

        Mono<FullSentInformalNotificationV1> informalNotification = pnDeliveryClient.getSentInformalNotification(
                xPagopaPnUid,
                CxTypeMapper.cxTypeMapper.convertDeliveryInformalPAB2BCXType(xPagopaPnCxType),
                xPagopaPnCxId,
                iun,
                xPagopaPnCxGroups
        ).onErrorMap(WebClientResponseException.class, pnBffExceptionUtility::wrapException);

        return informalNotification.flatMap(notification ->
                pnCampaignClient.getCampaignDetail(notification.getCampaignId(), xPagopaPnCxId)
                        .onErrorMap(WebClientResponseException.class, pnBffExceptionUtility::wrapException)
                        .map(campaignDetail -> InformalNotificationSentMapper.modelMapper.mapSentInformalNotificationDetail(
                                notification,
                                extractCampaignChannels(campaignDetail, notification)
                        ))
        );
    }

    /**
     * Retrieve the timeline of the informal sent notification
     *
     * @param xPagopaPnUid      User Identifier
     * @param xPagopaPnCxType   Public Administration Type
     * @param xPagopaPnCxId     Public Administration id
     * @param iun               Informal Notification IUN
     * @param xPagopaPnCxGroups Public Administration Group id List
     * @return the timeline of the informal notification
     */
    public Mono<BffFullSentInformalNotificationTimelineV1> getSentInformalNotificationTimeline(
            String xPagopaPnUid,
            CxTypeAuthFleet xPagopaPnCxType,
            String xPagopaPnCxId,
            String iun,
            List<String> xPagopaPnCxGroups
    ) {
        log.info("Get sent informal notification timeline - senderId: {} - iun: {}", xPagopaPnCxId, iun);

        Mono<FullSentInformalNotificationV1> informalNotification = pnDeliveryClient.getSentInformalNotification(
                xPagopaPnUid,
                CxTypeMapper.cxTypeMapper.convertDeliveryInformalPAB2BCXType(xPagopaPnCxType),
                xPagopaPnCxId,
                iun,
                xPagopaPnCxGroups
        ).onErrorMap(WebClientResponseException.class, pnBffExceptionUtility::wrapException);

        return informalNotification.map(InformalNotificationTimelineMapper.modelMapper::mapSentInformalNotificationTimeline);
    }

    /**
     * Retrieve a document attached to the informal sent notification
     *
     * @param xPagopaPnUid      User Identifier
     * @param xPagopaPnCxType   Public Administration Type
     * @param xPagopaPnCxId     Public Administration id
     * @param iun               Informal Notification IUN
     * @param docIdx            The document index
     * @param xPagopaPnCxGroups Public Administration Group id List
     * @return the requested attached document
     */
    public Mono<BffDocumentDownloadMetadataResponse> getSentInformalNotificationDocument(
            String xPagopaPnUid,
            CxTypeAuthFleet xPagopaPnCxType,
            String xPagopaPnCxId,
            String iun,
            Integer docIdx,
            List<String> xPagopaPnCxGroups
    ) {
        log.info("Get sent informal notification document - senderId: {} - iun: {} - docIdx: {}", xPagopaPnCxId, iun, docIdx);

        Mono<NotificationAttachmentDownloadMetadataResponse> informalNotificationDocument = pnDeliveryClient.getSentInformalNotificationDocument(
                xPagopaPnUid,
                CxTypeMapper.cxTypeMapper.convertDeliveryInformalPAB2BCXType(xPagopaPnCxType),
                xPagopaPnCxId,
                iun,
                docIdx,
                xPagopaPnCxGroups
        ).onErrorMap(WebClientResponseException.class, pnBffExceptionUtility::wrapException);

        return informalNotificationDocument.map(NotificationDownloadDocumentMapper.modelMapper::mapSentInformalAttachmentDownloadResponse);
    }

    /**
     * Retrieve the attachment document of a payment for the informal sent notification
     *
     * @param xPagopaPnUid      User Identifier
     * @param xPagopaPnCxType   Public Administration Type
     * @param xPagopaPnCxId     Public Administration id
     * @param iun               Informal Notification IUN
     * @param recipientIdx      The recipient index
     * @param attachmentName    Type of the payment (PAGOPA or F24)
     * @param xPagopaPnCxGroups Public Administration Group id List
     * @param attachmentIdx     Index of the payment
     * @return the requested payment document
     */
    public Mono<BffDocumentDownloadMetadataResponse> getSentInformalNotificationAttachment(
            String xPagopaPnUid,
            CxTypeAuthFleet xPagopaPnCxType,
            String xPagopaPnCxId,
            String iun,
            Integer recipientIdx,
            String attachmentName,
            List<String> xPagopaPnCxGroups,
            Integer attachmentIdx
    ) {
        log.info("Get sent informal notification payment attachment - senderId: {} - iun: {} - recipientIdx: {}", xPagopaPnCxId, iun, recipientIdx);

        Mono<NotificationAttachmentDownloadMetadataResponse> informalNotificationAttachment = pnDeliveryClient.getSentInformalNotificationAttachment(
                xPagopaPnUid,
                CxTypeMapper.cxTypeMapper.convertDeliveryInformalPAB2BCXType(xPagopaPnCxType),
                xPagopaPnCxId,
                iun,
                recipientIdx,
                attachmentName,
                xPagopaPnCxGroups,
                attachmentIdx
        ).onErrorMap(WebClientResponseException.class, pnBffExceptionUtility::wrapException);

        return informalNotificationAttachment.map(NotificationDownloadDocumentMapper.modelMapper::mapSentInformalAttachmentDownloadResponse);
    }

    /**
     * Creates a list of campaign channels applicable to the notification recipient,
     * filtering the workflow steps by the recipient type of the first recipient.
     * Campaign data is retrieved from pn-campaign.
     * The SEND channel is always added to the resulting list.
     * If the workflow or its steps are null, only the SEND channel is returned.
     *
     * @param campaignDetail - The detail of the campaign
     * @param notification   - The informal notification, used to get the recipient type
     * @return A list of campaign channels for the notification recipient type, including SEND.
     */
    private List<BffNotificationChannelType> extractCampaignChannels(
            Campaign campaignDetail,
            FullSentInformalNotificationV1 notification
    ) {
        RecipientType recipientType = RecipientType.fromValue(
                notification.getRecipients().get(0).getRecipientType().getValue());

        List<BffNotificationChannelType> channels =
                new ArrayList<>();

        if (campaignDetail.getWorkflow() != null
                && campaignDetail.getWorkflow().getSteps() != null) {
            channels = campaignDetail.getWorkflow().getSteps().stream()
                    .filter(workflowStep -> workflowStep.getRecipientType().contains(recipientType))
                    .map(workflowStep -> BffNotificationChannelType.fromValue(workflowStep.getChannel().getValue()))
                    .distinct()
                    .collect(Collectors.toCollection(ArrayList::new));
        }

        channels.add(BffNotificationChannelType.SEND);
        return channels;
    }
}