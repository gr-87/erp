package com.erp.common.controller;

import com.erp.common.result.R;
import com.erp.common.service.OssService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传接口
 */
@Tag(name = "文件管理")
@RestController
@RequestMapping("/api/v1/file")
@RequiredArgsConstructor
public class FileController {

    private final OssService ossService;

    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    public R<Map<String, String>> upload(
            @Parameter(description = "文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "文件夹") @RequestParam(value = "folder", defaultValue = "common") String folder) {
        
        String url = ossService.uploadFile(file, folder);
        
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("name", file.getOriginalFilename());
        return R.ok(result);
    }

    @Operation(summary = "上传头像")
    @PostMapping("/upload/avatar")
    public R<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String url = ossService.uploadFile(file, "avatar");
        
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        return R.ok(result);
    }

    @Operation(summary = "上传商品图片")
    @PostMapping("/upload/goods")
    public R<Map<String, String>> uploadGoods(@RequestParam("file") MultipartFile file) {
        String url = ossService.uploadFile(file, "goods");
        
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        return R.ok(result);
    }

    @Operation(summary = "删除文件")
    @DeleteMapping("/delete")
    public R<Void> delete(@RequestParam("url") String url) {
        ossService.deleteFile(url);
        return R.ok();
    }
}
