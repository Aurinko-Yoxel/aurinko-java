package com.yoxel.aurinko.bean;

import com.google.api.client.util.DateTime;
import com.google.api.client.util.Key;
import com.yoxel.aurinko.bean.sub.AurMeetingParticipant;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class AurMeeting extends AurIdEntity {

    @Key
    private String provider;

    @Key
    private String status;

    @Key
    private DateTime actualStart;

    @Key
    private DateTime actualEnd;

    @Key
    private List<AurMeetingParticipant> participants;
}
