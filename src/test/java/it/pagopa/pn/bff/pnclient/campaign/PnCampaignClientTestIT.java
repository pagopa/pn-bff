package it.pagopa.pn.bff.pnclient.campaign;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import it.pagopa.pn.bff.mocks.CampaignMock;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockserver.client.MockServerClient;
import org.mockserver.integration.ClientAndServer;
import org.mockserver.model.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.test.StepVerifier;

import static org.mockserver.integration.ClientAndServer.startClientAndServer;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
class PnCampaignClientTestIT {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static ClientAndServer mockServer;
    private static MockServerClient mockServerClient;

    private final String campaignsListPath =
            "/campaign/v1/campaigns";

    private final String campaignDetailPath =
            campaignsListPath + "/" + CampaignMock.CAMPAIGN_ID;
    private final String campaignStatisticsPath =
            campaignDetailPath + "/statistics";

    private final CampaignMock campaignMock = new CampaignMock();

    @Autowired
    private PnCampaignClient pnCampaignClient;

    @BeforeAll
    public static void startMockServer() {
        mockServer = startClientAndServer(9998);
        mockServerClient = new MockServerClient("localhost", 9998);
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.registerModule(new JavaTimeModule());
    }

    @AfterAll
    public static void stopMockServer() {
        mockServerClient.close();
        mockServer.stop();
    }

    @AfterEach
    public void resetMockServerClient() {
        mockServerClient.reset();
    }

    @Test
    void listCampaigns() throws JsonProcessingException {
        String response = objectMapper.writeValueAsString(
                campaignMock.getCampaignSearchResponseMock()
        );

        mockServerClient.when(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignsListPath)
                        .withQueryStringParameter("size", "10")
                        .withQueryStringParameter("nextPagesKey", "next-page-key")
        ).respond(
                response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(response)
        );

        StepVerifier.create(
                        pnCampaignClient.listCampaigns(
                                CampaignMock.SENDER_ID,
                                10,
                                "next-page-key"
                        )
                )
                .expectNext(campaignMock.getCampaignSearchResponseMock())
                .verifyComplete();

        mockServerClient.verify(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignsListPath)
                        .withQueryStringParameter("size", "10")
                        .withQueryStringParameter("nextPagesKey", "next-page-key")
        );
    }

    @Test
    void listCampaignsError() {
        mockServerClient.when(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignsListPath)
                        .withQueryStringParameter("size", "10")
                        .withQueryStringParameter("nextPagesKey", "next-page-key")
        ).respond(
                response().withStatusCode(404)
        );

        StepVerifier.create(
                        pnCampaignClient.listCampaigns(
                                CampaignMock.SENDER_ID,
                                10,
                                "next-page-key"
                        )
                )
                .expectError(WebClientResponseException.NotFound.class)
                .verify();

        mockServerClient.verify(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignsListPath)
                        .withQueryStringParameter("size", "10")
                        .withQueryStringParameter("nextPagesKey", "next-page-key")
        );
    }

    @Test
    void getCampaignDetail() throws JsonProcessingException {
        String response = objectMapper.writeValueAsString(
                campaignMock.getCampaignDetailMock()
        );

        mockServerClient.when(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignDetailPath)
        ).respond(
                response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(response)
        );

        StepVerifier.create(
                        pnCampaignClient.getCampaignDetail(
                                CampaignMock.CAMPAIGN_ID,
                                CampaignMock.SENDER_ID
                        )
                )
                .expectNext(campaignMock.getCampaignDetailMock())
                .verifyComplete();

        mockServerClient.verify(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignDetailPath)
        );
    }

    @Test
    void getCampaignDetailError() {
        mockServerClient.when(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignDetailPath)
        ).respond(
                response().withStatusCode(404)
        );

        StepVerifier.create(
                        pnCampaignClient.getCampaignDetail(
                                CampaignMock.CAMPAIGN_ID,
                                CampaignMock.SENDER_ID
                        )
                )
                .expectError(WebClientResponseException.NotFound.class)
                .verify();

        mockServerClient.verify(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignDetailPath)
        );
    }

    @Test
    void getCampaignStatistics() throws JsonProcessingException {
        String response = objectMapper.writeValueAsString(
                campaignMock.getCampaignStatisticsResponseMock()
        );

        mockServerClient.when(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignStatisticsPath)
        ).respond(
                response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(response)
        );

        StepVerifier.create(
                        pnCampaignClient.getCampaignStatistics(
                                CampaignMock.CAMPAIGN_ID,
                                CampaignMock.SENDER_ID
                        )
                )
                .expectNext(campaignMock.getCampaignStatisticsResponseMock())
                .verifyComplete();

        mockServerClient.verify(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignStatisticsPath)
        );
    }

    @Test
    void getCampaignStatisticsError() {
        mockServerClient.when(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignStatisticsPath)
        ).respond(
                response().withStatusCode(404)
        );

        StepVerifier.create(
                        pnCampaignClient.getCampaignStatistics(
                                CampaignMock.CAMPAIGN_ID,
                                CampaignMock.SENDER_ID
                        )
                )
                .expectError(WebClientResponseException.NotFound.class)
                .verify();

        mockServerClient.verify(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignStatisticsPath)
        );
    }

    @Test
    void listCampaignsWithoutNextPagesKey() throws JsonProcessingException {
        String response = objectMapper.writeValueAsString(
                campaignMock.getCampaignSearchResponseMock()
        );

        mockServerClient.when(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignsListPath)
                        .withQueryStringParameter("size", "10")
        ).respond(
                response()
                        .withStatusCode(200)
                        .withContentType(MediaType.APPLICATION_JSON)
                        .withBody(response)
        );

        StepVerifier.create(
                        pnCampaignClient.listCampaigns(
                                CampaignMock.SENDER_ID,
                                10,
                                null
                        )
                )
                .expectNext(campaignMock.getCampaignSearchResponseMock())
                .verifyComplete();

        mockServerClient.verify(
                request()
                        .withMethod("GET")
                        .withHeader("x-pagopa-pn-cx-id", CampaignMock.SENDER_ID)
                        .withPath(campaignsListPath)
                        .withQueryStringParameter("size", "10")
        );
    }
}
