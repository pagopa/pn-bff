package it.pagopa.pn.bff.mappers.notifications;

import it.pagopa.pn.bff.generated.openapi.msclient.delivery_recipient.model.FullReceivedInformalNotificationV1;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_recipient.model.InformalTimelineElementV1;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Contact;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.BffSenderContactV1;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.BffFullInformalNotificationV1;
import it.pagopa.pn.bff.mocks.InformalNotificationDetailMock;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InformalNotificationReceivedMapperTest {

    private final InformalNotificationDetailMock mock = new InformalNotificationDetailMock();

    @Test
    void testMapNotificationNull() {
        BffFullInformalNotificationV1 result =
                InformalNotificationReceivedMapper.modelMapper.mapReceivedInformalNotificationDetail(null);
        assertNull(result);
    }

    @Test
    void testMapReceivedInformalNotificationDetail() {
        FullReceivedInformalNotificationV1 notification = mock.getInformalNotificationMock();

        BffFullInformalNotificationV1 result =
                InformalNotificationReceivedMapper.modelMapper.mapReceivedInformalNotificationDetail(notification);

        assertNotNull(result);
        assertEquals(notification.getIun(), result.getIun());
        assertEquals(notification.getSenderDenomination(), result.getSenderDenomination());
        assertEquals(notification.getCampaignId(), result.getCampaignId());
        assertEquals(notification.getSubject(), result.getSubject());
        assertEquals(notification.getGroup(), result.getGroup());
        assertEquals(notification.getSentAt(), result.getSentAt());
        // fields added on the BFF schema
        assertEquals(InformalNotificationDetailMock.SENDER_PA_ID, result.getSenderPaId());
        assertEquals(Boolean.TRUE, result.getDocumentsAvailable());

        // timeline
        List<InformalTimelineElementV1> sourceTimeline = notification.getTimeline();
        List<it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.InformalTimelineElementV1> mappedTimeline =
                result.getTimeline();

        assertNotNull(mappedTimeline);
        assertEquals(sourceTimeline.size(), mappedTimeline.size());

        InformalTimelineElementV1 sourceRequestAccepted = sourceTimeline.get(1);
        it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.InformalTimelineElementV1 mappedRequestAccepted =
                mappedTimeline.get(1);

        assertEquals(sourceRequestAccepted.getElementId(), mappedRequestAccepted.getElementId());
        assertNotNull(sourceRequestAccepted.getCategory());
        assertEquals(sourceRequestAccepted.getCategory().getValue(), mappedRequestAccepted.getCategory().getValue());
        assertEquals(sourceRequestAccepted.getEventTimestamp(), mappedRequestAccepted.getEventTimestamp());
        assertNotNull(mappedRequestAccepted.getDetails());
        assertEquals(InformalNotificationDetailMock.NOTIFICATION_REQUEST_ID,
                mappedRequestAccepted.getDetails().getNotificationRequestId());
        assertEquals(InformalNotificationDetailMock.PA_PROTOCOL_NUMBER,
                mappedRequestAccepted.getDetails().getPaProtocolNumber());
        assertEquals(InformalNotificationDetailMock.IDEMPOTENCE_TOKEN,
                mappedRequestAccepted.getDetails().getIdempotenceToken());
    }

    @Test
    void testFiledAtFromRequestAcceptedTimelineElement() {
        FullReceivedInformalNotificationV1 notification = mock.getInformalNotificationMock();

        BffFullInformalNotificationV1 result =
                InformalNotificationReceivedMapper.modelMapper.mapReceivedInformalNotificationDetail(notification);

        assertNotNull(result);
        assertEquals(InformalNotificationDetailMock.FILED_AT, result.getFiledAt());
    }

    @Test
    void testFiledAtNullWhenNoRequestAcceptedElement() {
        FullReceivedInformalNotificationV1 notification = mock.getInformalNotificationWithoutRequestAcceptedMock();

        BffFullInformalNotificationV1 result =
                InformalNotificationReceivedMapper.modelMapper.mapReceivedInformalNotificationDetail(notification);

        assertNotNull(result);
        assertNull(result.getFiledAt());
    }

    @Test
    void testMapSenderContact() {
        Contact senderContact = new Contact()
                .email("sender@example.com")
                .pec("sender@pec.example.com")
                .phone("+390212345678")
                .web("https://example.com");

        BffSenderContactV1 result =
                InformalNotificationReceivedMapper.modelMapper.mapSenderContact(senderContact);

        assertNotNull(result);
        assertEquals(senderContact.getEmail(), result.getEmail());
        assertEquals(senderContact.getPec(), result.getPec());
        assertEquals(senderContact.getPhone(), result.getPhone());
        assertEquals(senderContact.getWeb(), result.getSite());
    }

    @Test
    void testMapSenderContactNull() {
        BffSenderContactV1 result =
                InformalNotificationReceivedMapper.modelMapper.mapSenderContact(null);

        assertNull(result);
    }

    @Test
    void testMapSenderContactWithMissingFields() {
        Contact senderContact = new Contact()
                .email("sender@example.com");

        BffSenderContactV1 result =
                InformalNotificationReceivedMapper.modelMapper.mapSenderContact(senderContact);

        assertNotNull(result);
        assertEquals(senderContact.getEmail(), result.getEmail());
        assertNull(result.getPec());
        assertNull(result.getPhone());
        assertNull(result.getSite());
    }

    @Test
    void testMapSenderContacts() {
        Contact firstContact = new Contact()
                .email("first@example.com")
                .pec("first@pec.example.com")
                .phone("+390212345678")
                .web("https://first.example.com");

        Contact secondContact = new Contact()
                .email("second@example.com")
                .pec("second@pec.example.com")
                .phone("+390298765432")
                .web("https://second.example.com");

        List<BffSenderContactV1> result =
                InformalNotificationReceivedMapper.modelMapper.mapSenderContacts(
                        List.of(firstContact, secondContact));

        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals(firstContact.getEmail(), result.get(0).getEmail());
        assertEquals(firstContact.getPec(), result.get(0).getPec());
        assertEquals(firstContact.getPhone(), result.get(0).getPhone());
        assertEquals(firstContact.getWeb(), result.get(0).getSite());

        assertEquals(secondContact.getEmail(), result.get(1).getEmail());
        assertEquals(secondContact.getPec(), result.get(1).getPec());
        assertEquals(secondContact.getPhone(), result.get(1).getPhone());
        assertEquals(secondContact.getWeb(), result.get(1).getSite());
    }

    @Test
    void testMapSenderContactsNull() {
        List<BffSenderContactV1> result =
                InformalNotificationReceivedMapper.modelMapper.mapSenderContacts(null);

        assertNull(result);
    }

    @Test
    void testMapSenderContactsEmpty() {
        List<BffSenderContactV1> result =
                InformalNotificationReceivedMapper.modelMapper.mapSenderContacts(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
