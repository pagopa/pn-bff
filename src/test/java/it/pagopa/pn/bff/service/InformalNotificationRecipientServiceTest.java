package it.pagopa.pn.bff.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.pagopa.pn.bff.exceptions.PnBffException;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.BffDocumentDownloadMetadataResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Campaign;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Contact;
import it.pagopa.pn.bff.pnclient.campaign.PnCampaignClient;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.BffFullInformalNotificationV1;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.CxTypeAuthFleet;
import it.pagopa.pn.bff.mocks.InformalNotificationDetailMock;
import it.pagopa.pn.bff.mappers.notifications.NotificationDownloadDocumentMapper;
import it.pagopa.pn.bff.mocks.NotificationDownloadDocumentMock;
import it.pagopa.pn.bff.mocks.NotificationsReceivedMock;
import it.pagopa.pn.bff.mocks.UserMock;
import it.pagopa.pn.bff.pnclient.delivery.PnDeliveryClientRecipientImpl;
import it.pagopa.pn.bff.utils.PnBffExceptionUtility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

class InformalNotificationRecipientServiceTest {

    private PnDeliveryClientRecipientImpl pnDeliveryClient;
    private PnCampaignClient pnCampaignClient;
    private InformalNotificationRecipientService service;
    private InformalNotificationDetailMock notificationMock;
    private NotificationDownloadDocumentMock documentMock;

    @BeforeEach
    void setup() {
        pnDeliveryClient = mock(PnDeliveryClientRecipientImpl.class);
        pnCampaignClient = mock(PnCampaignClient.class);

        service = new InformalNotificationRecipientService(
                pnDeliveryClient,
                pnCampaignClient,
                new PnBffExceptionUtility(new ObjectMapper())
        );

        notificationMock = new InformalNotificationDetailMock();
        documentMock = new NotificationDownloadDocumentMock();
    }

    @Test
    void getInformalNotificationDetailEnrichesSenderContacts() {
        Contact contact = new Contact()
                .email("sender@example.com")
                .pec("sender@pec.example.com")
                .phone("+390212345678")
                .web("https://example.com");

        Campaign campaign = new Campaign()
                .senderContacts(List.of(contact));

        String campaignId = notificationMock
                .getInformalNotificationMock().getCampaignId();

        mockNotificationDetail();

        when(pnCampaignClient.getCampaignDetail(
                campaignId,
                InformalNotificationDetailMock.SENDER_PA_ID))
                .thenReturn(Mono.just(campaign));

        StepVerifier.create(getInformalNotificationDetail())
                .assertNext(notification -> {
                    assertNotNull(notification.getSenderContacts());
                    assertEquals(1, notification.getSenderContacts().size());
                    assertEquals(contact.getEmail(),
                            notification.getSenderContacts().get(0).getEmail());
                    assertEquals(contact.getPec(),
                            notification.getSenderContacts().get(0).getPec());
                    assertEquals(contact.getPhone(),
                            notification.getSenderContacts().get(0).getPhone());
                    assertEquals(contact.getWeb(),
                            notification.getSenderContacts().get(0).getSite());
                })
                .verifyComplete();

        verify(pnCampaignClient).getCampaignDetail(
                campaignId,
                InformalNotificationDetailMock.SENDER_PA_ID);
    }

    @Test
    void getInformalNotificationDetailIgnoresSenderContactsError() {
        mockNotificationDetail();

        String campaignId = notificationMock
                .getInformalNotificationMock().getCampaignId();

        when(pnCampaignClient.getCampaignDetail(
                campaignId,
                InformalNotificationDetailMock.SENDER_PA_ID))
                .thenReturn(Mono.error(
                        new RuntimeException("Sender contacts unavailable")));

        StepVerifier.create(getInformalNotificationDetail())
                .assertNext(notification -> {
                    assertEquals(InformalNotificationDetailMock.IUN,
                            notification.getIun());
                    assertNull(notification.getSenderContacts());
                })
                .verifyComplete();

        verify(pnCampaignClient).getCampaignDetail(
                campaignId,
                InformalNotificationDetailMock.SENDER_PA_ID);
    }

    @Test
    void getInformalNotificationDetailError() {
        when(pnDeliveryClient.getReceivedInformalNotification(
                Mockito.anyString(), Mockito.any(), Mockito.anyString(), Mockito.anyString(),
                Mockito.anyString(), Mockito.anyList(), Mockito.anyString()
        )).thenReturn(Mono.error(new WebClientResponseException(404, "Not Found", null, null, null)));

        StepVerifier.create(getInformalNotificationDetail())
                .expectErrorMatches(error -> error instanceof PnBffException
                        && ((PnBffException) error).getProblem().getStatus() == 404)
                .verify();

        verifyNoInteractionsAfterMainDetailError();
    }

    @Test
    void getInformalNotificationDocument() {
        when(pnDeliveryClient.getReceivedInformalNotificationDocument(
                Mockito.anyString(), Mockito.any(), Mockito.anyString(), Mockito.anyString(),
                Mockito.anyString(), Mockito.anyInt(), Mockito.anyList(), Mockito.anyString()
        )).thenReturn(Mono.just(documentMock.getRecipientAttachmentMock()));

        StepVerifier.create(requestInformalNotificationDocument())
                .expectNext(NotificationDownloadDocumentMapper.modelMapper
                        .mapReceivedAttachmentDownloadResponse(documentMock.getRecipientAttachmentMock()))
                .verifyComplete();
    }

    @Test
    void getInformalNotificationDocumentError() {
        when(pnDeliveryClient.getReceivedInformalNotificationDocument(
                Mockito.anyString(), Mockito.any(), Mockito.anyString(), Mockito.anyString(),
                Mockito.anyString(), Mockito.anyInt(), Mockito.anyList(), Mockito.anyString()
        )).thenReturn(Mono.error(new WebClientResponseException(404, "Not Found", null, null, null)));

        StepVerifier.create(requestInformalNotificationDocument())
                .expectErrorMatches(error -> error instanceof PnBffException
                        && ((PnBffException) error).getProblem().getStatus() == 404)
                .verify();
    }

    @Test
    void getInformalNotificationPaymentAttachment() {
        when(pnDeliveryClient.getReceivedInformalNotificationPaymentAttachment(
                Mockito.anyString(), Mockito.any(), Mockito.anyString(), Mockito.anyString(),
                Mockito.anyString(), Mockito.anyString(), Mockito.anyList(), Mockito.anyString(),
                Mockito.anyInt()
        )).thenReturn(Mono.just(documentMock.getRecipientAttachmentMock()));

        StepVerifier.create(requestInformalNotificationPaymentAttachment())
                .expectNext(NotificationDownloadDocumentMapper.modelMapper
                        .mapReceivedAttachmentDownloadResponse(documentMock.getRecipientAttachmentMock()))
                .verifyComplete();
    }

    @Test
    void getInformalNotificationPaymentAttachmentError() {
        when(pnDeliveryClient.getReceivedInformalNotificationPaymentAttachment(
                Mockito.anyString(), Mockito.any(), Mockito.anyString(), Mockito.anyString(),
                Mockito.anyString(), Mockito.anyString(), Mockito.anyList(), Mockito.anyString(),
                Mockito.anyInt()
        )).thenReturn(Mono.error(new WebClientResponseException(404, "Not Found", null, null, null)));

        StepVerifier.create(requestInformalNotificationPaymentAttachment())
                .expectErrorMatches(error -> error instanceof PnBffException
                        && ((PnBffException) error).getProblem().getStatus() == 404)
                .verify();
    }

    @Test
    void getInformalNotificationDetailEnrichesMultipleSenderContacts() {
        Contact firstContact = new Contact()
                .email("first@example.com")
                .web("https://first.example.com");

        Contact secondContact = new Contact()
                .email("second@example.com")
                .web("https://second.example.com");

        Campaign campaign = new Campaign()
                .senderContacts(List.of(firstContact, secondContact));

        mockNotificationDetail();

        when(pnCampaignClient.getCampaignDetail(
                notificationMock.getInformalNotificationMock().getCampaignId(),
                InformalNotificationDetailMock.SENDER_PA_ID))
                .thenReturn(Mono.just(campaign));

        StepVerifier.create(getInformalNotificationDetail())
                .assertNext(notification -> {
                    assertNotNull(notification.getSenderContacts());
                    assertEquals(2, notification.getSenderContacts().size());

                    assertEquals(firstContact.getEmail(),
                            notification.getSenderContacts().get(0).getEmail());
                    assertEquals(firstContact.getWeb(),
                            notification.getSenderContacts().get(0).getSite());

                    assertEquals(secondContact.getEmail(),
                            notification.getSenderContacts().get(1).getEmail());
                    assertEquals(secondContact.getWeb(),
                            notification.getSenderContacts().get(1).getSite());
                })
                .verifyComplete();
    }

    @Test
    void getInformalNotificationDetailWithNullSenderContacts() {
        Campaign campaign = new Campaign()
                .senderContacts(null);

        mockNotificationDetail();

        when(pnCampaignClient.getCampaignDetail(
                notificationMock.getInformalNotificationMock().getCampaignId(),
                InformalNotificationDetailMock.SENDER_PA_ID))
                .thenReturn(Mono.just(campaign));

        StepVerifier.create(getInformalNotificationDetail())
                .assertNext(notification -> {
                    assertEquals(InformalNotificationDetailMock.IUN,
                            notification.getIun());
                    assertNull(notification.getSenderContacts());
                })
                .verifyComplete();
    }

    @Test
    void getInformalNotificationDetailWithEmptySenderContacts() {
        Campaign campaign = new Campaign()
                .senderContacts(List.of());

        mockNotificationDetail();

        when(pnCampaignClient.getCampaignDetail(
                notificationMock.getInformalNotificationMock().getCampaignId(),
                InformalNotificationDetailMock.SENDER_PA_ID))
                .thenReturn(Mono.just(campaign));

        StepVerifier.create(getInformalNotificationDetail())
                .assertNext(notification -> {
                    assertEquals(InformalNotificationDetailMock.IUN,
                            notification.getIun());
                    assertNull(notification.getSenderContacts());
                })
                .verifyComplete();
    }

    @Test
    void getInformalNotificationDetailWithEmptyCampaignResponse() {
        mockNotificationDetail();

        when(pnCampaignClient.getCampaignDetail(
                notificationMock.getInformalNotificationMock().getCampaignId(),
                InformalNotificationDetailMock.SENDER_PA_ID))
                .thenReturn(Mono.empty());

        StepVerifier.create(getInformalNotificationDetail())
                .assertNext(notification -> {
                    assertEquals(InformalNotificationDetailMock.IUN,
                            notification.getIun());
                    assertNull(notification.getSenderContacts());
                })
                .verifyComplete();
    }

    private void mockNotificationDetail() {
        when(pnDeliveryClient.getReceivedInformalNotification(
                Mockito.anyString(),
                Mockito.any(),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyString(),
                Mockito.anyList(),
                Mockito.anyString()
        )).thenReturn(Mono.just(notificationMock.getInformalNotificationMock()));
    }

    private Mono<BffFullInformalNotificationV1> getInformalNotificationDetail() {
        return service.getInformalNotificationDetail(
                "user-id",
                CxTypeAuthFleet.PF,
                "cx-id",
                "WEB",
                InformalNotificationDetailMock.IUN,
                List.of("group-id"),
                "details"
        );
    }

    private Mono<BffDocumentDownloadMetadataResponse> requestInformalNotificationDocument() {
        return service.getInformalNotificationDocument(
                UserMock.PN_UID, CxTypeAuthFleet.PF, UserMock.PN_CX_ID,
                NotificationsReceivedMock.SOURCE_CHANNEL, InformalNotificationDetailMock.IUN, 0,
                UserMock.PN_CX_GROUPS, NotificationsReceivedMock.SOURCE_CHANNEL_DETAILS
        );
    }

    private Mono<BffDocumentDownloadMetadataResponse> requestInformalNotificationPaymentAttachment() {
        return service.getInformalNotificationDocument(
                UserMock.PN_UID, CxTypeAuthFleet.PF, UserMock.PN_CX_ID,
                NotificationsReceivedMock.SOURCE_CHANNEL, InformalNotificationDetailMock.IUN,
                "PAGOPA", UserMock.PN_CX_GROUPS, NotificationsReceivedMock.SOURCE_CHANNEL_DETAILS, 0
        );
    }

    private void verifyNoInteractionsAfterMainDetailError() {
        verifyNoInteractions(pnCampaignClient);
    }
}
