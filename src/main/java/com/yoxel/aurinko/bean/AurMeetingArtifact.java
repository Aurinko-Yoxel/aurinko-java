package com.yoxel.aurinko.bean;

import com.google.api.client.util.DateTime;
import com.google.api.client.util.Key;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class AurMeetingArtifact extends AurLiveIdEntity {

    @Key
    private String type;

    @Key
    private String meetingId;

    @Key
    private String provider;

    @Key
    private DateTime meetingStart;

    @Key
    private DateTime meetingEnd;

    @Key
    private String calendarEventId;

    @Key
    private String subject;

    public static class Page extends AurTokenPage<AurMeetingArtifact> {
    }
}
