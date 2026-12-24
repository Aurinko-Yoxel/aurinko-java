package com.yoxel.aurinko.bean.sub;

import com.google.api.client.json.GenericJson;
import com.google.api.client.util.Key;
import lombok.Data;

@Data
public class AurMeetingParticipant extends GenericJson {

    @Key
    private String email;

    @Key
    private String displayName;

    @Key
    private String role;

    @Key
    private Integer durationSeconds;
}
