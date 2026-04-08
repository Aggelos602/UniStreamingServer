package com.aggelos;

import net.bramp.ffmpeg.FFmpeg;
import net.bramp.ffmpeg.FFprobe;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class VideoStreamer {
    private static final String VIDEOS_DIR = Paths.get("src", "videos").toString() + "/";
    private static FFmpeg ffmpeg;
    private static FFprobe ffprobe;

    static {
        try {
            ffmpeg = new FFmpeg("/usr/bin/ffmpeg");
            ffprobe = new FFprobe("/usr/bin/ffprobe");
        } catch (IOException e) {
            System.err.println("Warning: FFmpeg or FFprobe not found. Make sure FFmpeg is installed and in PATH.");
        }
    }

    public static void streamVideo(String videoName, String resolution, OutputStream outputStream) throws Exception {
        if (ffmpeg == null || ffprobe == null) {
            throw new Exception("FFmpeg not initialized. Make sure FFmpeg is installed and in PATH.");
        }

        Path videoPath = Paths.get(VIDEOS_DIR, videoName);
        if (!Files.exists(videoPath)) {
            throw new IOException("Video file not found: " + videoPath);
        }

        InputStream ffmpegOutput = getFfmpegOutput(resolution, videoPath);

        byte[] buffer = new byte[8192];
        int bytesRead;

        while ((bytesRead = ffmpegOutput.read(buffer)) != -1) {
            outputStream.write(buffer, 0, bytesRead);
            outputStream.flush();
        }
    }

    private static InputStream getFfmpegOutput(String resolution, Path videoPath) throws IOException {
        String[] dimensions = getResolutionDimensions(resolution);
        String width = dimensions[0];
        String height = dimensions[1];

        ProcessBuilder pb = new ProcessBuilder(
                "ffmpeg",
                "-i", videoPath.toString(),
                "-c:v", "libx264",
                "-preset", "ultrafast",
                "-s", width + "x" + height,
                "-c:a", "aac",
                "-b:a", "128k",
                "-f", "mp4",
                "-movflags", "frag_keyframe+empty_moov",
                "pipe:1"
        );

        pb.redirectErrorStream(true);
        Process process = pb.start();

        return process.getInputStream();
    }

    private static String[] getResolutionDimensions(String resolution) {
        return switch (resolution.toLowerCase()) {
            case "240p" -> new String[]{"426", "240"};
            case "360p" -> new String[]{"640", "360"};
            case "480p" -> new String[]{"854", "480"};
            case "720p" -> new String[]{"1280", "720"};
            case "1080p" -> new String[]{"1920", "1080"};
            default -> new String[]{"1280", "720"};
        };
    }

    private static String formatDuration(long ms) {
        if (ms <= 0) return "00:00:00";
        long totalSeconds = ms / 1000;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public static boolean videoExists(String videoName) {
        System.out.println("Current working dir: " + Paths.get("").toAbsolutePath());
        Path videoPath = Paths.get(VIDEOS_DIR, videoName);
        return Files.exists(videoPath);
    }

    public static String[] getAvailableVideos() throws IOException {
        Path videosPath = Paths.get(VIDEOS_DIR);
        if (!Files.exists(videosPath)) {
            return new String[0];
        }
        return Files.list(videosPath)
                .filter(Files::isRegularFile)
                .map(p -> p.getFileName().toString())
                .toArray(String[]::new);
    }
}

