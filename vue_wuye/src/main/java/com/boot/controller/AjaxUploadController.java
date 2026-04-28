package com.boot.controller;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping(value = "/ajaxupload", produces = "application/json; charset=utf-8")
public class AjaxUploadController extends BaseController {

    // Allowed image extensions whitelist
    private static final List<String> ALLOWED_EXT = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");
    // Allowed MIME types whitelist
    private static final List<String> ALLOWED_MIME = Arrays.asList(
            "image/jpeg", "image/png", "image/gif", "image/webp");

    @Value("${file.upload.path:D:/upfiles/}")
    private String uploadPath;

    @PostMapping("upload.action")
    @ResponseBody
    public Map<String, Object> upload(@RequestParam(value = "image", required = false) MultipartFile file) {
        Map<String, Object> map = new HashMap<String, Object>();

        if (file == null || file.isEmpty()) {
            map.put("success", false);
            map.put("message", "未选择文件");
            return map;
        }

        // 1. Extension whitelist check
        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.contains(".")) {
            map.put("success", false);
            map.put("message", "不支持的文件类型");
            return map;
        }
        String ext = originalName.substring(originalName.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_EXT.contains(ext)) {
            map.put("success", false);
            map.put("message", "不支持的文件类型，仅允许：jpg/jpeg/png/gif/webp");
            return map;
        }

        // 2. MIME type double-check to prevent spoofed extensions
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME.contains(contentType.toLowerCase())) {
            map.put("success", false);
            map.put("message", "文件MIME类型不合法");
            return map;
        }

        // 3. UUID-based filename to prevent enumeration
        String newFileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;

        // 4. Save to configured physical path (outside web root)
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File targetFile = new File(dir, newFileName);

        try {
            file.transferTo(targetFile);
            map.put("success", true);
            map.put("url", newFileName);
            map.put("message", "上传成功");
        } catch (Exception e) {
            map.put("success", false);
            map.put("message", "上传失败：" + e.getMessage());
        }
        return map;
    }
}
