package server.ll2;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class Ll2ClientTest {

    @Test
    void 응답을_읽고_필수값이_없는_항목은_건너뛴다() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        Ll2Client client = new Ll2Client(builder, "https://ll2.test/2.3.0");
        server.expect(requestTo("https://ll2.test/2.3.0/launches/upcoming/?mode=detailed&limit=50"))
                .andRespond(withSuccess(new ClassPathResource("ll2/upcoming.json"), MediaType.APPLICATION_JSON));

        var snapshots = client.fetchUpcoming(50);

        assertThat(snapshots).singleElement().satisfies(s -> {
            assertThat(s.net()).isEqualTo(Instant.parse("2026-12-04T18:30:00Z"));
            assertThat(s.netPrecision()).isEqualTo("MIN");
            assertThat(s.providerId()).isEqualTo(121L);
            assertThat(s.rocketName()).isEqualTo("Falcon 9");
            assertThat(s.locationName()).startsWith("Cape Canaveral");
            assertThat(s.missionName()).isNull();
            assertThat(s.imageUrl()).isEqualTo("https://example.com/a.png");
            assertThat(s.thumbnailUrl()).isEqualTo("https://example.com/a_thumb.png");
            assertThat(s.providerAbbrev()).isEqualTo("SpX");
            assertThat(s.providerCountryCode()).isEqualTo("US");
            assertThat(s.locationId()).isEqualTo(12L);
            assertThat(s.webcastLive()).isTrue();
            // 우선순위 순으로 놓고 http(s)가 아닌 주소는 버린다.
            assertThat(s.details().videos()).extracting("title").containsExactly("first", "second");
            assertThat(s.details().links()).extracting("url").containsExactly("https://example.com/info");
            assertThat(s.details().timeline()).extracting("label", "relativeTime")
                    .containsExactly(org.assertj.core.groups.Tuple.tuple("Liftoff", "PT0S"));
        });
        server.verify();
    }
}
