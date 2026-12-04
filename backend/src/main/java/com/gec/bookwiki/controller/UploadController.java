package com.gec.bookwiki.controller;

import com.gec.bookwiki.resp.CommonResp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传控制器
 * 上传图片到项目 upload 目录，返回可访问的相对路径 /image/xxx.jpg
 */
@RestController
@RequestMapping("/upload")
public class UploadController {

    private static final Logger LOG = LoggerFactory.getLogger(UploadController.class);

    /**
     * 上传文件（电子书封面等图片）
     */
    @PostMapping
    public CommonResp upload(@RequestParam("file") MultipartFile file) {
        CommonResp resp = new CommonResp<>(true, "上传成功", null);
        try {
            // 校验文件类型：只允许图片
            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }
            String[] allowExt = {".jpg", ".jpeg", ".png", ".gif", ".webp"};
            boolean allow = false;
            for (String e : allowExt) {
                if (e.equalsIgnoreCase(ext)) {
                    allow = true;
                    break;
                }
            }
            if (!allow) {
                resp.setSuccess(false);
                resp.setMessage("只支持 jpg/png/gif/webp 格式的图片");
                return resp;
            }

            // 文件名用 UUID 重新生成，防止重名和中文文件名乱码
            String newName = UUID.randomUUID().toString().replace("-", "") + ext.toLowerCase();
            // 上传目录用绝对路径：IDEA运行时工作目录=项目模块目录，upload 目录会创建在项目下
            // 注意：不能用相对路径，Tomcat的transferTo会把相对路径解析到临时目录导致找不到路径
            String uploadDir = System.getProperty("user.dir") + File.separator + "upload" + File.separator;
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File dest = new File(uploadDir + newName);
            file.transferTo(dest);

            // 返回相对路径，前端展示时拼接服务器地址
            resp.setContent("/image/" + newName);
            LOG.info("文件上传成功: {}", dest.getAbsolutePath());
        } catch (IOException e) {
            resp.setSuccess(false);
            resp.setMessage("上传失败：" + e.getMessage());
            LOG.error("文件上传失败", e);
        }
        return resp;
    }
}
