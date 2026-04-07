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

    public static Map<String, Object> StartStreaming(List<String> body){
        for(int i = 0; i<body.size(); i++){
            System.out.println("Body[" + i +"]: " + body.get(i));
        }

        return null;
    }

}
