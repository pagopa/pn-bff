package it.pagopa.pn.bff.mappers.notifications;

import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Campaign;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.CampaignSearchResponse;
import it.pagopa.pn.bff.generated.openapi.msclient.campaign.model.Workflow;
import it.pagopa.pn.bff.generated.openapi.msclient.delivery_informal_pa_web.model.InformalNotificationSearchResponse;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.BffCampaignDetailResponseV1;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.BffCampaignSearchResponseV1;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.BffInformalSenderNotificationSearchResponse;
import it.pagopa.pn.bff.generated.openapi.server.v1.dto.notifications.ChannelType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;
import org.mapstruct.IterableMapping;
import org.mapstruct.NullValueMappingStrategy;

import java.util.Collections;
import java.util.List;

/**
 * Mapstruct mapper interface, used to map the Campaigns API models to the BFF API models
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
            CampaignSearchResponse campaignSearchResponse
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
    BffCampaignDetailResponseV1 mapCampaignDetail(Campaign campaign);

    @IterableMapping(
            nullValueMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT
    )
    List<ChannelType> mapWorkflowToChannels(List<Workflow> workflow);

    /**
     * Maps a Workflow to the ChannelType used in that workflow step
     *
     * @param workflow the Workflow to map
     * @return the mapped ChannelType
     */
    default ChannelType mapWorkflowToChannelType(Workflow workflow) {
        return ChannelType.fromValue(workflow.getChannel().getValue());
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