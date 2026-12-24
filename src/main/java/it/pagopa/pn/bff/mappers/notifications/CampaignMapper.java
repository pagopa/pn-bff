package it.pagopa.pn.bff.mappers.notifications;

import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Campaign;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.CampaignSearchResponseV1;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Workflow;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.WorkflowStep;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign_web.model.CampaignStatisticsResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_web.model.InformalNotificationSearchResponse;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapstruct mapper interface, used to map the Campaign API models to the BFF API models
 */
@Mapper
public interface CampaignMapper {

    CampaignMapper modelMapper = Mappers.getMapper(CampaignMapper.class);

    @Mapping(
            source = "nextPagesKey",
            target = "nextPagesKey",
            qualifiedByName = "mapNextPagesKey"
    )
    BffCampaignSearchResponseV1 toBffCampaignSearchResponse(
            CampaignSearchResponseV1 campaignSearchResponse
    );

    @Named("mapNextPagesKey")
    default List<String> mapNextPagesKey(String nextPagesKey) {
        return nextPagesKey == null
                ? Collections.emptyList()
                : Collections.singletonList(nextPagesKey);
    }

    /**
     * Maps a Campaign to a BffCampaignDetailResponseV1
     *
     * @param campaign the Campaign to map
     * @return the mapped BffCampaignDetailResponseV1
     */
    @Mapping(source = "descriptionScope", target = "description")
    @Mapping(source = "workflow", target = "channels")
    @Mapping(source = "status", target = "campaignStatus")
    @Mapping(source = "ioInfo.serviceName", target = "serviceName")
    BffCampaignDetailResponseV1 mapCampaignDetail(Campaign campaign);

    /**
     * Maps a CampaignStatisticsResponse to a BffCampaignStatisticsResponseV1
     *
     * @param campaignStatisticsResponse the CampaignStatisticsResponse to map
     * @return the mapped BffCampaignStatisticsResponseV1
     */
    BffCampaignStatisticsResponseV1 mapCampaignStatistics(
            CampaignStatisticsResponse campaignStatisticsResponse
    );

    /**
     * Maps the workflow steps to the list of campaign channels
     *
     * @param workflow the Workflow to map
     * @return the mapped list of ChannelType
     */
    default List<ChannelType> mapWorkflowToChannels(Workflow workflow) {
        if (workflow == null || workflow.getSteps() == null) {
            return Collections.emptyList();
        }

        return workflow.getSteps().stream()
                .map(this::mapWorkflowToChannelType)
                .collect(Collectors.toList());
    }

    /**
     * Maps a WorkflowStep to its ChannelType
     *
     * @param workflowStep the WorkflowStep to map
     * @return the mapped ChannelType
     */
    default ChannelType mapWorkflowToChannelType(WorkflowStep workflowStep) {
        return ChannelType.fromValue(workflowStep.getChannel().getValue());
    }

    /**
     * Maps an InformalNotificationSearchResponse to a BffInformalSenderNotificationSearchResponse
     *
     * @param informalNotificationSearchResponse the InformalNotificationSearchResponse to map
     * @return the mapped BffInformalSenderNotificationSearchResponse
     */
    BffInformalSenderNotificationSearchResponse toBffInformalSenderNotificationSearchResponse(
            InformalNotificationSearchResponse informalNotificationSearchResponse
    );
}