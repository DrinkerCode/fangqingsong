package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.entity.User;
import com.fangqingsong.mapper.UserMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.UUID;

@RestController
@RequestMapping("/api/file")
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);
    // 生产环境：使用服务器绝对路径 /www/wwwroot/uploads/
    // 开发环境：使用项目根目录的 uploads/
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";
    
    @Resource
    private UserMapper userMapper;

    @PostMapping("/upload-avatar")
    public Response<?> uploadAvatar(HttpServletRequest request, @RequestParam("avatar") MultipartFile file) {
        if (file.isEmpty()) {
            return Response.error("文件不能为空");
        }

        // 确保上传目录存在
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = UUID.randomUUID() + extension;
        String filePath = UPLOAD_DIR + fileName;

        try {
            // 保存文件
            file.transferTo(new File(filePath));
            // 返回文件访问路径
            String fileUrl = "/uploads/" + fileName;
            return Response.success(fileUrl);
        } catch (IOException e) {
            return Response.error("文件上传失败");
        }
    }

    /**
     * 上传图片文件（返回 URL）
     */
    @PostMapping("/upload-image")
    public Response<?> uploadImage(HttpServletRequest request, @RequestParam("image") MultipartFile file) {
        log.info("========== 开始接收图片上传请求 ==========");
        log.info("请求 URL: {}", request.getRequestURL());
        log.info("请求方法：{}", request.getMethod());
        log.info("文件名：{}", file.getOriginalFilename());
        log.info("文件大小：{} bytes", file.getSize());
        
        if (file.isEmpty()) {
            log.error("✗ 文件不能为空");
            return Response.error("文件不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            log.error("✗ 文件类型不正确：{}", contentType);
            return Response.error("只能上传图片文件");
        }

        // 确保上传目录存在
        File uploadDir = new File(UPLOAD_DIR);
        log.info("上传目录路径：{}", uploadDir.getAbsolutePath());
        log.info("上传目录是否存在：{}", uploadDir.exists());
        
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            log.info("创建上传目录结果：{}", created);
            if (!created) {
                log.error("✗ 无法创建上传目录：{}", uploadDir.getAbsolutePath());
                return Response.error("无法创建上传目录");
            }
        }
        
        log.info("✓ 上传目录准备完成：{}", UPLOAD_DIR);

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null ? 
            originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
        String filePath = UPLOAD_DIR + fileName;

        try {
            // 保存文件
            file.transferTo(new File(filePath));
            log.info("✓ 文件已保存：{}", filePath);
            
            // 返回文件访问路径（带时间戳防止缓存）
            String fileUrl = "/uploads/" + fileName + "?t=" + System.currentTimeMillis();
            log.info("✓ 图片上传成功，URL: {}", fileUrl);
            log.info("========== 图片上传流程结束 ==========");
            
            return Response.success(fileUrl);
        } catch (IOException e) {
            log.error("✗ 文件保存失败：{}", e.getMessage(), e);
            log.error("========== 图片上传失败 ==========");
            return Response.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 使用 Base64 上传头像（直接保存 Base64 到数据库）
     */
    @PostMapping("/upload-avatar-base64")
    public Response<?> uploadAvatarBase64(HttpServletRequest request, @RequestBody AvatarUploadRequest uploadRequest) {
        log.info("========== 开始接收头像上传请求 ==========");
        log.info("请求 URL: {}", request.getRequestURL());
        log.info("请求方法：{}", request.getMethod());
        log.info("Content-Type: {}", request.getContentType());
        
        if (uploadRequest == null || uploadRequest.imageBase64 == null || uploadRequest.imageBase64.isEmpty()) {
            log.error("✗ 图片数据为空");
            return Response.error("图片数据不能为空");
        }

        log.info("✓ 接收到 Base64 数据，长度：{} 字符", uploadRequest.imageBase64.length());
        
        try {
            // 获取当前用户 ID（从 Token 中）
            Long userId = (Long) request.getAttribute("userId");
            if (userId == null) {
                log.error("✗ 未找到用户 ID，无法更新头像");
                return Response.error("未登录");
            }
            
            log.info("✓ 当前用户 ID: {}", userId);
            
            // 直接保存完整的 Base64 数据到数据库
            String base64Data = uploadRequest.imageBase64;
            
            // 更新数据库中的用户头像（保存完整的 Base64 字符串）
            User user = new User();
            user.setId(userId);
            user.setAvatar(base64Data);
            userMapper.updateById(user);
            
            log.info("✓ 数据库用户头像已更新（保存 Base64 数据）");
            log.info("✓ 头像上传成功！");
            log.info("========== 头像上传流程结束 ==========");
            return Response.success(base64Data);
        } catch (Exception e) {
            log.error("✗ 未知异常：{}", e.getMessage(), e);
            log.error("========== 头像上传失败 ==========");
            return Response.error("上传失败：" + e.getMessage());
        }
    }

    // 内部类用于接收请求
    public static class AvatarUploadRequest {
        public String imageBase64;
    }

}