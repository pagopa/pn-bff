package it.pagopa.pn.bff.pnclient.delivery;

import it.pagopa.pn.bff.generated.openapi.msclient.delivery_b2b_pa.api.NewNotificationApi;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_b2b_pa.api.SenderReadB2BApi;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_b2b_pa.model.*;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.api.SenderReadInformalNotificationB2BApi;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.FullSentInformalNotificationV1;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_web.api.SenderInformalReadWebApi;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_web.model.InformalNotificationSearchResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_web.model.InformalNotificationStatusV1;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_pa_web_campaign.api.CampaignsApi;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_pa_web_campaign.model.CampaignDetail;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_pa_web_campaign.model.CampaignSearchResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_web_pa.api.SenderReadWebApi;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_web_pa.model.LegalNotificationSearchResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_web_pa.model.NotificationStatusV26;
import it.pagopa.pn.bff.utils.CommonUtility;
import it.pagopa.pn.commons.log.PnLogger;
import lombok.CustomLog;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Component
@CustomLog
@RequiredArgsConstructor
public class PnDeliveryClientPAImpl {

    private final SenderReadB2BApi senderReadB2BApi;
    private final SenderReadWebApi senderReadWebApi;
    private final NewNotificationApi newNotificationApi;
    private final CampaignsApi campaignsApi;
    private final SenderInformalReadWebApi senderInformalReadWebApi;
    private final SenderReadInformalNotificationB2BApi senderReadInformalNotificationB2BApi;

    public Mono<LegalNotificationSearchResponse> searchSentNotifications(String xPagopaPnUid, it.pagopa.pn.bff.generated.openapi.msclient.delivery_web_pa.model.CxTypeAuthFleet xPagopaPnCxType,
                                                                         String xPagopaPnCxId, OffsetDateTime startDate,
                                                                         OffsetDateTime endDate, List<String> xPagopaPnCxGroups,
                                                                         String recipientId, NotificationStatusV26 status,
                                                                         String iunMatch, Integer size, String nextPagesKey) {
        log.logInvokingExternalService(PnLogger.EXTERNAL_SERVICES.PN_DELIVERY, "searchSentNotification");

        return senderReadWebApi.searchSentNotification(
                xPagopaPnUid,
                xPagopaPnCxType,
                xPagopaPnCxId,
                startDate,
                endDate,
                xPagopaPnCxGroups,
                recipientId,
                status,
                iunMatch,
                size,
                nextPagesKey
        );
    }

    public Mono<FullSentNotificationV29> getSentNotification(String xPagopaPnUid, CxTypeAuthFleet xPagopaPnCxType,
                                                             String xPagopaPnCxId, String iun,
                                                             List<String> xPagopaPnCxGroups) {
        log.logInvokingExternalService(PnLogger.EXTERNAL_SERVICES.PN_DELIVERY, "getSentNotificationV29");

        return senderReadB2BApi.getSentNotificationV29(
                xPagopaPnUid,
                xPagopaPnCxType,
                xPagopaPnCxId,
                iun,
                xPagopaPnCxGroups
        );
    }

    public Mono<NotificationAttachmentDownloadMetadataResponse> getSentNotificationDocument(String xPagopaPnUid, CxTypeAuthFleet xPagopaPnCxType,
                                                                                            String xPagopaPnCxId, String iun, Integer docIdx,
                                                                                            List<String> xPagopaPnCxGroups) {
        log.logInvokingExternalService(PnLogger.EXTERNAL_SERVICES.PN_DELIVERY, "getSentNotificationDocument");

        return senderReadB2BApi.getSentNotificationDocument(
                xPagopaPnUid,
                xPagopaPnCxType,
                xPagopaPnCxId,
                iun,
                docIdx,
                xPagopaPnCxGroups
        );
    }

    public Mono<NotificationAttachmentDownloadMetadataResponse> getSentNotificationPayment(String xPagopaPnUid, CxTypeAuthFleet xPagopaPnCxType,
                                                                                           String xPagopaPnCxId, String iun, Integer recipientIdx,
                                                                                           String attachmentName, List<String> xPagopaPnCxGroups,
                                                                                           Integer attachmentIdx) {
        log.logInvokingExternalService(PnLogger.EXTERNAL_SERVICES.PN_DELIVERY, "getSentNotificationAttachment");

        return senderReadB2BApi.getSentNotificationAttachment(
                xPagopaPnUid,
                xPagopaPnCxType,
                xPagopaPnCxId,
                iun,
                recipientIdx,
                attachmentName,
                xPagopaPnCxGroups,
                attachmentIdx
        );
    }

    public Mono<NewNotificationResponse> newSentNotification(String xPagopaPnUid, CxTypeAuthFleet xPagopaPnCxType,
                                                             String xPagopaPnCxId, NewNotificationRequestV26 NewNotificationRequestV26,
                                                             List<String> xPagopaPnCxGroups) {
        log.logInvokingExternalService(PnLogger.EXTERNAL_SERVICES.PN_DELIVERY, "sendNewNotificationV25");

        return newNotificationApi.sendNewNotificationV26(
                xPagopaPnUid,
                xPagopaPnCxType,
                xPagopaPnCxId,
                CommonUtility.SourceChannel.WEB.name(),
                NewNotificationRequestV26,
                xPagopaPnCxGroups,
                null,
                null
        );
    }

    public Flux<PreLoadResponse> preSignedUpload(String xPagopaPnUid, CxTypeAuthFleet xPagopaPnCxType,
                                                 String xPagopaPnCxId, List<PreLoadRequest> preLoadRequest) {
        log.logInvokingExternalService(PnLogger.EXTERNAL_SERVICES.PN_DELIVERY, "presignedUploadRequest");

        return newNotificationApi.presignedUploadRequest(
                xPagopaPnUid,
                xPagopaPnCxType,
                xPagopaPnCxId,
                preLoadRequest
        );
    }

    public Mono<CampaignSearchResponse> listCampaigns(
            UUID senderId,
            Integer size,
            String nextPagesKey
    ) {
        log.logInvokingExternalService(
                PnLogger.EXTERNAL_SERVICES.PN_DELIVERY,
                "listCampaigns"
        );

        return campaignsApi.listCampaigns(
                senderId,
                size,
                nextPagesKey
        );
    }

    public Mono<CampaignDetail> getCampaignDetail(String campaignId, UUID senderId) {
        log.logInvokingExternalService(PnLogger.EXTERNAL_SERVICES.PN_DELIVERY, "getCampaignDetail");

        return campaignsApi.getCampaign(campaignId, senderId);
    }

    public Mono<InformalNotificationSearchResponse> searchInformalSentNotifications(
            String xPagopaPnUid,
            it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_web.model.CxTypeAuthFleet xPagopaPnCxType,
            String xPagopaPnCxId,
            String campaignId,
            OffsetDateTime startDate,
            OffsetDateTime endDate,
            List<String> xPagopaPnCxGroups,
            String recipientId,
            String iunMatch,
            List<InformalNotificationStatusV1>  status,
            Boolean viewed,
            Boolean delivered,
            Boolean paid,
            Integer size,
            String nextPagesKey
    ) {

        log.logInvokingExternalService(PnLogger.EXTERNAL_SERVICES.PN_DELIVERY, "searchInformalSentNotification");

        return senderInformalReadWebApi.searchInformalSentNotification(
                xPagopaPnUid,
                xPagopaPnCxType,
                xPagopaPnCxId,
                campaignId,
                startDate,
                endDate,
                xPagopaPnCxGroups,
                recipientId,
                iunMatch,
                status,
                viewed,
                delivered,
                paid,
                size,
                nextPagesKey
        );
    }

    public Mono<FullSentInformalNotificationV1> getSentInformalNotification(
            String xPagopaPnUid,
            it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.CxTypeAuthFleet xPagopaPnCxType,
            String xPagopaPnCxId,
            String iun,
            List<String> xPagopaPnCxGroups
    ) {
        log.logInvokingExternalService(PnLogger.EXTERNAL_SERVICES.PN_DELIVERY, "getSentInformalNotificationV1");

        return senderReadInformalNotificationB2BApi.getSentInformalNotificationV1(
                xPagopaPnUid,
                xPagopaPnCxType,
                xPagopaPnCxId,
                iun,
                xPagopaPnCxGroups,
                true
        );
    }

    public Mono<it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.NotificationAttachmentDownloadMetadataResponse> getSentInformalNotificationDocument(
            String xPagopaPnUid,
            it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.CxTypeAuthFleet xPagopaPnCxType,
            String xPagopaPnCxId,
            String iun,
            Integer docIdx,
            List<String> xPagopaPnCxGroups
    ) {
        log.logInvokingExternalService(PnLogger.EXTERNAL_SERVICES.PN_DELIVERY, "getSentInformalNotificationDocument");

        return senderReadInformalNotificationB2BApi.getSentInformalNotificationDocument(
                xPagopaPnUid,
                xPagopaPnCxType,
                xPagopaPnCxId,
                iun,
                docIdx,
                xPagopaPnCxGroups
        );
    }

    public Mono<it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.NotificationAttachmentDownloadMetadataResponse> getSentInformalNotificationAttachment(
            String xPagopaPnUid,
            it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_b2b.model.CxTypeAuthFleet xPagopaPnCxType,
            String xPagopaPnCxId,
            String iun,
            Integer recipientIdx,
            String attachmentName,
            List<String> xPagopaPnCxGroups,
            Integer attachmentIdx
    ) {
        log.logInvokingExternalService(PnLogger.EXTERNAL_SERVICES.PN_DELIVERY, "getSentInformalNotificationAttachment");

        return senderReadInformalNotificationB2BApi.getSentInformalNotificationAttachment(
                xPagopaPnUid,
                xPagopaPnCxType,
                xPagopaPnCxId,
                iun,
                recipientIdx,
                attachmentName,
                xPagopaPnCxGroups,
                attachmentIdx
        );
    }
}