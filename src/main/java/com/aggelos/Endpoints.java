package com.aggelos;

import java.util.List;
import java.util.Map;

public class Endpoints {
    public static Map<String, Object> GetResolutions() {
        return Map.of(
                "status", "ok",
                "data", List.of("240p", "360p", "480p", "720p", "1080p")
        );
    }

    public static Map<String, Object> GetFormats() {
        return Map.of(
                "status", "ok",
                "data", List.of("avi", "mp4", "mkv")
        );
    }

    public static Map<String, Object> StartStreaming(Map<String, Object> body){
        if (body == null || !body.containsKey("videoName") || !body.containsKey("resolution")) {
            return Map.of(
                    "status", "error",
                    "message", "Missing parameters. Required: videoName, resolution"
            );
        }

        String videoName = body.get("videoName").toString();
        String resolution = body.get("resolution").toString();

        System.out.println("Video Name: " + videoName);
        System.out.println("Resolution: " + resolution);

        if (!VideoStreamer.videoExists(videoName)) {
            return Map.of(
                    "status", "error",
                    "message", "Video not found: " + videoName
            );
        }

        List<String> validResolutions = List.of("240p", "360p", "480p", "720p", "1080p");
        if (!validResolutions.contains(resolution)) {
            return Map.of(
                    "status", "error",
                    "message", "Invalid resolution. Valid options: " + validResolutions
            );
        }

        return Map.of(
                "status", "ok",
                "message", "Streaming started",
                "videoName", videoName,
                "resolution", resolution
        );
    }

}
