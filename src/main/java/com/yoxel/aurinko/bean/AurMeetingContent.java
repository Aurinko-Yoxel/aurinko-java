package com.yoxel.aurinko.bean;

import com.google.api.client.json.GenericJson;
import com.google.api.client.util.Key;
import lombok.Data;

@Data
public class AurMeetingContent extends GenericJson {

    @Key
    private String format;

    @Key
    private String content;

    @Key
    private String webUrl;
}
