package com.camsen.model;

/** A room camera. Composition: every camera belongs to one room. */
public class Camera extends Device {
    private final String resolution;
    private final String streamUrl;

    public Camera(String id, String name, String roomName, String resolution, String streamUrl) {
        super(id, name, roomName);
        this.resolution = resolution;
        this.streamUrl = streamUrl;
    }

    public String getResolution() {
        return resolution;
    }

    public String getStreamUrl() {
        return streamUrl;
    }

    @Override
    protected void onStateChanged(boolean nowOn) {
        // A real implementation would start or stop the RTSP stream here.
    }

    @Override
    public String getTypeLabel() {
        return "Camera";
    }

    @Override
    public String getIconKey() {
        return "camera";
    }
}
