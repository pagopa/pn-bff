package it.pagopa.pn.bff.mappers.notifications;

import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Campaign;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.CampaignSearchResponseV1;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.ChannelType;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Workflow;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.WorkflowStep;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign_web.model.CampaignStatisticsResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_web.model.InformalNotificationSearchResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_web.model.InformalNotificationSearchRow;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.*;
import it.pagopa.pn.bff.mocks.CampaignMock;
import it.pagopa.pn.bff.mocks.InformalNotificationSearchMock;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CampaignMapperTest {

    private final CampaignMock campaignMock = new CampaignMock();
    private final InformalNotificationSearchMock informalNotificationSearchMock = new InformalNotificationSearchMock();

    @Test
    void testCampaignMapper() {
        CampaignSearchResponseV1 campaignSearchResponse =
                campaignMock.getCampaignSearchResponseMock();

        BffCampaignSearchResponseV1 bffCampaignSearchResponse =
                CampaignMapper.modelMapper.toBffCampaignSearchResponse(
                        campaignSearchResponse
                );

        assertNotNull(bffCampaignSearchResponse);

        assertEquals(
                campaignSearchResponse.getResultsPage().size(),
                bffCampaignSearchResponse.getResultsPage().size()
        );

        for (int i = 0; i < bffCampaignSearchResponse.getResultsPage().size(); i++) {
            assertEquals(
                    campaignSearchResponse.getResultsPage().get(i).getCampaignId(),
                    bffCampaignSearchResponse.getResultsPage().get(i).getCampaignId()
            );

            assertEquals(
                    campaignSearchResponse.getResultsPage().get(i).getSenderId(),
                    bffCampaignSearchResponse.getResultsPage().get(i).getSenderId()
            );

            assertEquals(
                    campaignSearchResponse.getResultsPage().get(i).getTitle(),
                    bffCampaignSearchResponse.getResultsPage().get(i).getTitle()
            );

            assertEquals(
                    campaignSearchResponse.getResultsPage().get(i).getCampaignStatus().getValue(),
                    bffCampaignSearchResponse.getResultsPage().get(i).getCampaignStatus().getValue()
            );

            assertEquals(
                    campaignSearchResponse.getResultsPage().get(i).getStartDate(),
                    bffCampaignSearchResponse.getResultsPage().get(i).getStartDate()
            );

            assertEquals(
                    campaignSearchResponse.getResultsPage().get(i).getEndDate(),
                    bffCampaignSearchResponse.getResultsPage().get(i).getEndDate()
            );

            assertEquals(
                    campaignSearchResponse.getResultsPage().get(i).getPfChannels().stream()
                            .map(ChannelType::getValue)
                            .toList(),
                    bffCampaignSearchResponse.getResultsPage().get(i).getPfChannels().stream()
                            .map(it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.ChannelType::getValue)
                            .toList()
            );

            assertEquals(
                    campaignSearchResponse.getResultsPage().get(i).getPgChannels().stream()
                            .map(ChannelType::getValue)
                            .toList(),
                    bffCampaignSearchResponse.getResultsPage().get(i).getPgChannels().stream()
                            .map(it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.ChannelType::getValue)
                            .toList()
            );
        }

        assertEquals(
                campaignSearchResponse.getMoreResult(),
                bffCampaignSearchResponse.getMoreResult()
        );

        assertNotNull(campaignSearchResponse.getNextPagesKey());

        assertEquals(
                List.of(campaignSearchResponse.getNextPagesKey()),
                bffCampaignSearchResponse.getNextPagesKey()
        );

        BffCampaignSearchResponseV1 nullResponse =
                CampaignMapper.modelMapper.toBffCampaignSearchResponse(null);

        assertNull(nullResponse);
    }

    @Test
    void testCampaignMapperWithoutNextPagesKey() {
        CampaignSearchResponseV1 campaignSearchResponse =
                campaignMock.getCampaignSearchResponseMock();

        campaignSearchResponse.setNextPagesKey(null);
        campaignSearchResponse.setMoreResult(false);

        BffCampaignSearchResponseV1 result =
                CampaignMapper.modelMapper.toBffCampaignSearchResponse(
                        campaignSearchResponse
                );

        assertNotNull(result);
        assertFalse(result.getMoreResult());
        assertEquals(List.of(), result.getNextPagesKey());
    }

    @Test
    void testMapCampaignDetail() {
        Campaign campaignDetail = campaignMock.getCampaignDetailMock();

        BffCampaignDetailResponseV1 result =
                CampaignMapper.modelMapper.mapCampaignDetail(campaignDetail);

        assertNotNull(result);
        assertEquals(campaignDetail.getCampaignId(), result.getCampaignId());
        assertEquals(campaignDetail.getTitle(), result.getTitle());
        assertEquals(campaignDetail.getDescriptionScope(), result.getDescription());
        assertEquals(campaignDetail.getStartDate(), result.getStartDate());
        assertNotNull(campaignDetail.getIoInfo());
        assertEquals(campaignDetail.getIoInfo().getServiceName(), result.getServiceName());
        assertEquals(campaignDetail.getStatus().getValue(), result.getCampaignStatus().getValue());
    }

    @Test
    void testMapCampaignDetailChannels() {
        Campaign campaignDetail = campaignMock.getCampaignDetailMock();

        assertNotNull(campaignDetail.getWorkflow());

        List<WorkflowStep> sourceWorkflowSteps =
                campaignDetail.getWorkflow().getSteps();

        assertNotNull(sourceWorkflowSteps);

        BffCampaignDetailResponseV1 result =
                CampaignMapper.modelMapper.mapCampaignDetail(campaignDetail);

        assertNotNull(result);

        List<it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.ChannelType>
                mappedChannels = result.getChannels();

        assertNotNull(mappedChannels);
        assertEquals(sourceWorkflowSteps.size(), mappedChannels.size());

        for (int i = 0; i < sourceWorkflowSteps.size(); i++) {
            assertEquals(
                    sourceWorkflowSteps.get(i).getChannel().getValue(),
                    mappedChannels.get(i).getValue()
            );
        }
    }

    @Test
    void testMapCampaignDetailWithNullWorkflow() {
        Campaign campaignDetail = campaignMock.getCampaignDetailMock();
        campaignDetail.setWorkflow(null);

        BffCampaignDetailResponseV1 result =
                CampaignMapper.modelMapper.mapCampaignDetail(campaignDetail);

        assertNotNull(result);
        assertNotNull(result.getChannels());
        assertTrue(result.getChannels().isEmpty());
    }

    @Test
    void testMapCampaignDetailWithNullWorkflowSteps() {
        Campaign campaignDetail = campaignMock.getCampaignDetailMock();

        Workflow workflow = new Workflow();
        workflow.setSteps(null);
        campaignDetail.setWorkflow(workflow);

        BffCampaignDetailResponseV1 result =
                CampaignMapper.modelMapper.mapCampaignDetail(campaignDetail);

        assertNotNull(result);
        assertNotNull(result.getChannels());
        assertTrue(result.getChannels().isEmpty());
    }

    @Test
    void testMapCampaignDetailWithNullIoInfo() {
        Campaign campaignDetail = campaignMock.getCampaignDetailMock();
        campaignDetail.setIoInfo(null);

        BffCampaignDetailResponseV1 result =
                CampaignMapper.modelMapper.mapCampaignDetail(campaignDetail);

        assertNotNull(result);
        assertNull(result.getServiceName());
    }

    @Test
    void testMapCampaignStatistics() {
        CampaignStatisticsResponse campaignStatistics =
                campaignMock.getCampaignStatisticsResponseMock();

        BffCampaignStatisticsResponseV1 result =
                CampaignMapper.modelMapper.mapCampaignStatistics(campaignStatistics);

        assertNotNull(result);
        assertEquals(campaignStatistics.getCampaignId(), result.getCampaignId());
        assertEquals(campaignStatistics.getLastCompletedTimestamp(),
                result.getLastCompletedTimestamp());

        assertNotNull(result.getStats());
        assertEquals(campaignStatistics.getStats().getTotalCount(),
                result.getStats().getTotalCount());
        assertEquals(campaignStatistics.getStats().getTotalRefusedCount(),
                result.getStats().getTotalRefusedCount());
        assertEquals(campaignStatistics.getStats().getSentOnChannelCount(),
                result.getStats().getSentOnChannelCount());
        assertEquals(campaignStatistics.getStats().getDeliveredCount(),
                result.getStats().getDeliveredCount());
        assertEquals(campaignStatistics.getStats().getViewedCount(),
                result.getStats().getViewedCount());

        assertNotNull(result.getStats().getViewed());
        assertEquals(campaignStatistics.getStats().getViewed().getFirstViewedCount(),
                result.getStats().getViewed().getFirstViewedCount());
    }

    @Test
    void testMapCampaignStatisticsWithNullResponse() {
        assertNull(CampaignMapper.modelMapper.mapCampaignStatistics(null));
    }

    @Test
    void testToBffInformalSenderNotificationSearchResponse() {
        InformalNotificationSearchResponse informalNotificationSearchResponse =
                informalNotificationSearchMock.getInformalNotificationSearchResponseMock();

        BffInformalSenderNotificationSearchResponse result =
                CampaignMapper.modelMapper.toBffInformalSenderNotificationSearchResponse(
                        informalNotificationSearchResponse
                );

        assertNotNull(result);
        assertEquals(informalNotificationSearchResponse.getMoreResult(), result.getMoreResult());
        assertEquals(informalNotificationSearchResponse.getNextPagesKey(), result.getNextPagesKey());

        List<InformalNotificationSearchRow> sourceRows =
                informalNotificationSearchResponse.getResultsPage();

        List<BffInformalSenderNotificationSearchRow> mappedRows =
                result.getResultsPage();

        assertEquals(sourceRows.size(), mappedRows.size());

        for (int i = 0; i < sourceRows.size(); i++) {
            assertEquals(sourceRows.get(i).getIun(), mappedRows.get(i).getIun());
            assertEquals(sourceRows.get(i).getRecipients(), mappedRows.get(i).getRecipients());

            assertEquals(
                    sourceRows.get(i).getNotificationStatus().getValue(),
                    mappedRows.get(i).getNotificationStatus().getValue()
            );

            assertEquals(
                    sourceRows.get(i).getCommunicationOutcomes().getViewed(),
                    mappedRows.get(i).getCommunicationOutcomes().getViewed()
            );

            assertEquals(
                    sourceRows.get(i).getCommunicationOutcomes().getDelivered(),
                    mappedRows.get(i).getCommunicationOutcomes().getDelivered()
            );

            assertEquals(
                    sourceRows.get(i).getCommunicationOutcomes().getPaid(),
                    mappedRows.get(i).getCommunicationOutcomes().getPaid()
            );
        }

        assertNull(
                CampaignMapper.modelMapper.toBffInformalSenderNotificationSearchResponse(null)
        );
    }
}