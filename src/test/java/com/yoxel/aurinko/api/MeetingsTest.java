package com.yoxel.aurinko.api;

import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.client.util.DateTime;
import com.yoxel.aurinko.apis.QueryParams;
import com.yoxel.aurinko.apis.SyncSupport.SyncScope;
import com.yoxel.aurinko.bean.AurMeeting;
import com.yoxel.aurinko.bean.AurMeetingArtifact;
import com.yoxel.aurinko.bean.AurMeetingContent;
import com.yoxel.aurinko.bean.AurMeetingRecording;
import com.yoxel.aurinko.bean.AurSyncStatus;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static com.yoxel.aurinko.apis.QueryParams.qp;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class MeetingsTest implements FakeHttpImpl {

    @Test
    void readMeeting() throws IOException {
        String data = """
                {
                  "id": "m1",
                  "provider": "msTeams",
                  "status": "held",
                  "actualStart": "2026-10-22T13:20:31.700Z",
                  "actualEnd": "2026-10-22T13:22:42.004Z",
                  "participants": [
                    {
                      "email": "alice@company.com",
                      "displayName": "Alice",
                      "role": "Organizer",
                      "durationSeconds": 127
                    }
                  ]
                }
                """;
        MockLowLevelHttpResponse mockResponse = successJsonResponse(data);
        MockHttpTransport mockTransport = buildFakeTransport(mockResponse);
        AurMeeting r = new Meetings(buildFakeHttp(mockTransport))
                .read("m1");

        assertThat(mockTransport.getLowLevelHttpRequest().getUrl())
                .isEqualTo("https://api.aurinko.io/v1/meetings/m1");

        assertThat(r).isNotNull();
        assertThat(r.getId()).isEqualTo("m1");
        assertThat(r.getProvider()).isEqualTo("msTeams");
        assertThat(r.getStatus()).isEqualTo("held");
        assertThat(r.getActualStart()).isEqualTo(DateTime.parseRfc3339("2026-10-22T13:20:31.700Z"));
        assertThat(r.getActualEnd()).isEqualTo(DateTime.parseRfc3339("2026-10-22T13:22:42.004Z"));
        assertThat(r.getParticipants().size()).isEqualTo(1);
        assertThat(r.getParticipants().get(0).getEmail()).isEqualTo("alice@company.com");
        assertThat(r.getParticipants().get(0).getDisplayName()).isEqualTo("Alice");
        assertThat(r.getParticipants().get(0).getRole()).isEqualTo("Organizer");
        assertThat(r.getParticipants().get(0).getDurationSeconds()).isEqualTo(127);
    }

    @Test
    void eventMeeting() throws IOException {
        String data = """
                {
                  "id": "m1"
                }
                """;
        MockLowLevelHttpResponse mockResponse = successJsonResponse(data);
        MockHttpTransport mockTransport = buildFakeTransport(mockResponse);
        AurMeeting r = new Calendars(buildFakeHttp(mockTransport))
                .calendarEvents("primary")
                .meeting("ev1");

        assertThat(mockTransport.getLowLevelHttpRequest().getUrl())
                .isEqualTo("https://api.aurinko.io/v1/calendars/primary/events/ev1/meeting");

        assertThat(r).isNotNull();
        assertThat(r.getId()).isEqualTo("m1");
    }

    @Test
    void occurrenceMeeting() throws IOException {
        String data = """
                {
                  "id": "m1"
                }
                """;
        MockLowLevelHttpResponse mockResponse = successJsonResponse(data);
        MockHttpTransport mockTransport = buildFakeTransport(mockResponse);
        AurMeeting r = new Calendars(buildFakeHttp(mockTransport))
                .calendarEvents("primary")
                .occurrences("master1")
                .meeting("2026-10-22T13:00:00Z");

        assertThat(mockTransport.getLowLevelHttpRequest().getUrl())
                .isEqualTo("https://api.aurinko.io/v1/calendars/primary/events/master1"
                        + "/occurrences/2026-10-22T13:00:00Z/meeting");

        assertThat(r).isNotNull();
        assertThat(r.getId()).isEqualTo("m1");
    }

    @Test
    void syncStart() throws IOException {
        String data = """
                {
                  "ready": true,
                  "syncUpdatedToken": "delta-1"
                }
                """;
        MockLowLevelHttpResponse mockResponse = successJsonResponse(data);
        MockHttpTransport mockTransport = buildFakeTransport(mockResponse);
        AurSyncStatus r = new Meetings(buildFakeHttp(mockTransport))
                .syncStart(QueryParams.of(
                        qp("timeMin", "2026-10-22T00:00:00Z"),
                        qp("type", "transcript"),
                        qp("type", "recording"),
                        qp("calendarId", "primary")
                ));

        assertThat(mockTransport.getLowLevelHttpRequest().getUrl())
                .isEqualTo("https://api.aurinko.io/v1/meetings/sync"
                        + "?timeMin=2026-10-22T00:00:00Z&type=transcript&type=recording&calendarId=primary");

        assertThat(r).isNotNull();
        assertThat(r.isReady()).isTrue();
        assertThat(r.getSyncUpdatedToken()).isEqualTo("delta-1");
    }

    @Test
    void syncUpdated() throws IOException {
        String data = """
                {
                  "length": 1,
                  "nextDeltaToken": "delta-2",
                  "records": [
                    {
                      "id": "a1",
                      "type": "transcript",
                      "meetingId": "m1",
                      "provider": "msTeams",
                      "meetingStart": "2026-10-22T13:20:31.700Z",
                      "meetingEnd": "2026-10-22T13:22:42.004Z",
                      "calendarEventId": "ev1",
                      "subject": "Weekly sync"
                    }
                  ]
                }
                """;
        MockLowLevelHttpResponse mockResponse = successJsonResponse(data);
        MockHttpTransport mockTransport = buildFakeTransport(mockResponse);
        AurMeetingArtifact.Page r = new Meetings(buildFakeHttp(mockTransport))
                .syncPage(SyncScope.UPDATED, "delta-1", null, QueryParams.EMPTY);

        assertThat(mockTransport.getLowLevelHttpRequest().getUrl())
                .isEqualTo("https://api.aurinko.io/v1/meetings/sync/updated?deltaToken=delta-1");

        assertThat(r).isNotNull();
        assertThat(r.getNextDeltaToken()).isEqualTo("delta-2");
        assertThat(r.getRecords().length).isEqualTo(1);
        AurMeetingArtifact artifact = r.getRecords()[0];
        assertThat(artifact.getId()).isEqualTo("a1");
        assertThat(artifact.getType()).isEqualTo("transcript");
        assertThat(artifact.getMeetingId()).isEqualTo("m1");
        assertThat(artifact.getProvider()).isEqualTo("msTeams");
        assertThat(artifact.getMeetingStart()).isEqualTo(DateTime.parseRfc3339("2026-10-22T13:20:31.700Z"));
        assertThat(artifact.getMeetingEnd()).isEqualTo(DateTime.parseRfc3339("2026-10-22T13:22:42.004Z"));
        assertThat(artifact.getCalendarEventId()).isEqualTo("ev1");
        assertThat(artifact.getSubject()).isEqualTo("Weekly sync");
    }

    @Test
    void transcript() throws IOException {
        String data = """
                {
                  "format": "text/vtt",
                  "content": "WEBVTT"
                }
                """;
        MockLowLevelHttpResponse mockResponse = successJsonResponse(data);
        MockHttpTransport mockTransport = buildFakeTransport(mockResponse);
        AurMeetingContent r = new Meetings(buildFakeHttp(mockTransport))
                .transcript("m1");

        assertThat(mockTransport.getLowLevelHttpRequest().getUrl())
                .isEqualTo("https://api.aurinko.io/v1/meetings/m1/transcript");

        assertThat(r).isNotNull();
        assertThat(r.getFormat()).isEqualTo("text/vtt");
        assertThat(r.getContent()).isEqualTo("WEBVTT");
    }

    @Test
    void recording() throws IOException {
        String data = """
                {
                  "url": "https://company.sharepoint.com/recording.mp4"
                }
                """;
        MockLowLevelHttpResponse mockResponse = successJsonResponse(data);
        MockHttpTransport mockTransport = buildFakeTransport(mockResponse);
        AurMeetingRecording r = new Meetings(buildFakeHttp(mockTransport))
                .recording("m1");

        assertThat(mockTransport.getLowLevelHttpRequest().getUrl())
                .isEqualTo("https://api.aurinko.io/v1/meetings/m1/recording");

        assertThat(r).isNotNull();
        assertThat(r.getUrl()).isEqualTo("https://company.sharepoint.com/recording.mp4");
    }

    @Test
    void summary() throws IOException {
        String data = """
                {
                  "format": "text/plain",
                  "content": "Summary",
                  "webUrl": "https://docs.google.com/document/d/1"
                }
                """;
        MockLowLevelHttpResponse mockResponse = successJsonResponse(data);
        MockHttpTransport mockTransport = buildFakeTransport(mockResponse);
        AurMeetingContent r = new Meetings(buildFakeHttp(mockTransport))
                .summary("m1");

        assertThat(mockTransport.getLowLevelHttpRequest().getUrl())
                .isEqualTo("https://api.aurinko.io/v1/meetings/m1/summary");

        assertThat(r).isNotNull();
        assertThat(r.getFormat()).isEqualTo("text/plain");
        assertThat(r.getContent()).isEqualTo("Summary");
        assertThat(r.getWebUrl()).isEqualTo("https://docs.google.com/document/d/1");
    }
}
