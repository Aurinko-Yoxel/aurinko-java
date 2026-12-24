package com.yoxel.aurinko.api;

import com.yoxel.aurinko.apis.ReadSupport;
import com.yoxel.aurinko.apis.SyncSupport;
import com.yoxel.aurinko.bean.AurMeeting;
import com.yoxel.aurinko.bean.AurMeetingArtifact;
import com.yoxel.aurinko.bean.AurMeetingContent;
import com.yoxel.aurinko.bean.AurMeetingRecording;
import com.yoxel.aurinko.http.HttpApiSupport;
import com.yoxel.aurinko.http.HttpImpl;

import java.io.IOException;

/**
 * Online meetings API: /meetings
 */
public class Meetings extends HttpApiSupport
        implements ReadSupport<AurMeeting, String>,
        SyncSupport<AurMeetingArtifact, AurMeetingArtifact.Page> {

    public Meetings(HttpImpl httpImpl) {
        super(httpImpl);
    }

    @Override
    public String entityPath() {
        return "/meetings";
    }

    @Override
    public Class<AurMeeting> entityClass() {
        return AurMeeting.class;
    }

    @Override
    public Class<AurMeetingArtifact.Page> entityPageClass() {
        return AurMeetingArtifact.Page.class;
    }

    @Override
    public String syncRootPath() {
        return "/meetings";
    }

    public AurMeetingContent transcript(String id) throws IOException {
        return httpGet(entityPath() + "/" + normalizeId(id) + "/transcript")
                .parseAs(AurMeetingContent.class);
    }

    public AurMeetingRecording recording(String id) throws IOException {
        return httpGet(entityPath() + "/" + normalizeId(id) + "/recording")
                .parseAs(AurMeetingRecording.class);
    }

    public AurMeetingContent summary(String id) throws IOException {
        return httpGet(entityPath() + "/" + normalizeId(id) + "/summary")
                .parseAs(AurMeetingContent.class);
    }
}
