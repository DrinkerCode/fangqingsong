package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternUtils;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/music")
public class MusicController {

    // 音乐文件存储路径（可以配置在 application.yml 中）
    private static final String MUSIC_STORAGE_PATH = "music/";

    /**
     * 获取音乐列表
     */
    @GetMapping("/list")
    public Response<?> getMusicList() {
        List<Map<String, Object>> musicList = new ArrayList<>();
        
        try {
            // 从 classpath:static/music/ 目录获取音乐文件
            ResourcePatternResolver patternResolver = ResourcePatternUtils.getResourcePatternResolver(null);
            Resource[] resources = patternResolver.getResources("classpath:static/music/*.mp3");
            
            for (Resource resource : resources) {
                if (resource.exists() && resource.isReadable()) {
                    String filename = resource.getFilename();
                    Map<String, Object> music = new HashMap<>();
                    music.put("id", filename.replace(".mp3", ""));
                    music.put("name", filename.replace(".mp3", ""));
                    music.put("url", "/api/music/play/" + filename);
                    music.put("format", "mp3");
                    musicList.add(music);
                }
            }
            
            // 如果 classpath 中没有，尝试从外部目录获取
            if (musicList.isEmpty()) {
                File musicDir = new File(MUSIC_STORAGE_PATH);
                if (musicDir.exists() && musicDir.isDirectory()) {
                    File[] files = musicDir.listFiles((dir, name) -> name.endsWith(".mp3"));
                    if (files != null) {
                        for (File file : files) {
                            Map<String, Object> music = new HashMap<>();
                            music.put("id", file.getName().replace(".mp3", ""));
                            music.put("name", file.getName().replace(".mp3", ""));
                            music.put("url", "/api/music/play/" + file.getName());
                            music.put("format", "mp3");
                            musicList.add(music);
                        }
                    }
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return Response.success(musicList);
    }

    /**
     * 播放音乐文件（流式传输，支持断点续传）
     */
    @GetMapping("/play/{filename}")
    public void playMusic(@PathVariable String filename, 
                         HttpServletRequest request,
                         HttpServletResponse response) {
        try {
            // 验证文件名，防止路径遍历攻击
            if (filename == null || filename.contains("..") || filename.contains("/")) {
                response.setStatus(400);
                return;
            }
            
            // 首先尝试从 classpath:static/music/ 获取
            Resource resource = new ClassPathResource("static/music/" + filename);
            
            // 如果 classpath 中没有，尝试从外部目录获取
            if (!resource.exists()) {
                resource = new org.springframework.core.io.FileSystemResource(MUSIC_STORAGE_PATH + filename);
            }
            
            if (!resource.exists()) {
                response.setStatus(404);
                response.getWriter().write("Music file not found");
                return;
            }
            
            // 设置响应头，支持流式播放和断点续传
            String contentType = "audio/mpeg";
            response.setContentType(contentType);
            response.setHeader("Content-Disposition", "inline; filename=\"" + filename + "\"");
            response.setHeader("Accept-Ranges", "bytes");
            
            // 获取文件大小
            long fileSize = resource.contentLength();
            response.setHeader("Content-Length", String.valueOf(fileSize));
            
            // 处理 Range 请求（支持拖动进度条）
            String rangeHeader = request.getHeader("Range");
            if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                String[] ranges = rangeHeader.substring(6).split("-");
                long start = Long.parseLong(ranges[0]);
                long end = ranges.length > 1 ? Long.parseLong(ranges[1]) : fileSize - 1;
                
                // 设置部分内容的响应头
                response.setStatus(206); // Partial Content
                response.setHeader("Content-Range", "bytes " + start + "-" + end + "/" + fileSize);
                response.setHeader("Content-Length", String.valueOf(end - start + 1));
                
                // 读取并发送部分内容
                try (InputStream inputStream = resource.getInputStream()) {
                    byte[] buffer = new byte[8192];
                    long skipped = inputStream.skip(start);
                    long toRead = end - start + 1;
                    
                    while (toRead > 0) {
                        int read = inputStream.read(buffer, 0, (int) Math.min(buffer.length, toRead));
                        if (read == -1) break;
                        response.getOutputStream().write(buffer, 0, read);
                        toRead -= read;
                    }
                }
            } else {
                // 完整文件传输
                try (InputStream inputStream = resource.getInputStream()) {
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        response.getOutputStream().write(buffer, 0, bytesRead);
                    }
                }
            }
            
            response.getOutputStream().flush();
            
        } catch (IOException e) {
            e.printStackTrace();
            try {
                response.setStatus(500);
                response.getWriter().write("Error streaming music file");
            } catch (IOException ex) {
                // ignore
            }
        }
    }

    /**
     * 检查音乐文件是否存在
     */
    @GetMapping("/check/{filename}")
    public Response<?> checkMusic(@PathVariable String filename) {
        boolean exists = false;
        
        try {
            // 验证文件名
            if (filename != null && !filename.contains("..") && !filename.contains("/")) {
                Resource resource = new ClassPathResource("static/music/" + filename);
                if (!resource.exists()) {
                    resource = new org.springframework.core.io.FileSystemResource(MUSIC_STORAGE_PATH + filename);
                }
                exists = resource.exists();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("exists", exists);
        result.put("filename", filename);
        
        return Response.success(result);
    }
}
