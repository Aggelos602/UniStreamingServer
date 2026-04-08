package com.aggelos;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import static com.aggelos.Endpoints.*;

public class ApiHelper {
    public static class ApiRequest {
        @SerializedName("body")
        private Map<String, Object> body;

        @SerializedName("method")
        private String method;

        @SerializedName("path")
        private String path;

        public String getMethod() {
            return method;
        }
        public String getPath() {
            return path;
        }
        public Map<String, Object> getBody() {
            if(getMethod().equals("post")) {
                return body;
            }
            return null;
        }
    }

    static ApiRequest ConvertToJson(String resp){
        Gson gson = new Gson();
        return gson.fromJson(resp, ApiRequest.class);
    }

    public Map<String, Object> Handle(String json) {
        json = json.trim();
        System.out.println("JSON " + json);

        ApiRequest req = ConvertToJson(json);
        System.out.println("M " + req.getMethod());
        System.out.println("P " + req.getPath());
        System.out.println("B " + req.getBody());

        if(req.getMethod().equals("get")){
            return Get(req.getPath());
        }

        if(req.getMethod().equals("post")){
            return Post(req.getPath(), req.getBody());
        }

        return null;
    }

    private Map<String, Object> Get(String path){
        Map<String, Object> response = switch (path) {
            case "getResolutions" -> GetResolutions();
            case "getFormats" -> GetFormats();
            default -> error("Unknown path");
        };

        return response;
    }

    private Map<String, Object> Post(String path, Map<String, Object> body) {
        Map<String, Object> response = switch (path) {
            case "startStreaming" -> StartStreaming(body);
            default -> error("Unknown path");
        };
        return response;
    }


    static Map<String, Object> error(String msg) {
        return Map.of("status", "error", "message", msg);
    }
}
