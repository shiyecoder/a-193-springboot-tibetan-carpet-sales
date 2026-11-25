package com.carpet.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.carpet.common.Result;
import com.carpet.entity.User;
import com.carpet.mapper.UserMapper;
import com.carpet.service.impl.UserServiceImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.*;

/**
 * AI 图片生成控制器（阿里云百炼）
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Value("${file.upload-path}")
    private String uploadPath;

    @Value("${ai.bailian.endpoint:https://dashscope.aliyuncs.com/api/v1/services/aigc/text2image/image-synthesis}")
    private String endpoint;

    @Value("${ai.bailian.api-key:}")
    private String apiKey;

    @Value("${ai.bailian.model:wanx2.1-t2i-turbo}")
    private String model;

    private final UserMapper userMapper;
    private final RestTemplate restTemplate = new RestTemplate();

    public AiController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /** 检查 AI 服务是否已配置 API Key */
    @GetMapping("/status")
    public Result<?> status() {
        Map<String, Object> data = new HashMap<>();
        boolean enabled = apiKey != null && !apiKey.trim().isEmpty();
        data.put("enabled", enabled);
        data.put("model", model);
        data.put("message", enabled ? "已配置" : "未配置百炼 API Key，请在 application.yml 中设置 ai.bailian.api-key 或配置环境变量 BAILIAN_API_KEY 后重启应用");
        return Result.success(data);
    }

    @PostMapping("/bailian/generate-carpet")
    public Result<?> generateCarpet(@RequestBody Map<String, Object> params,
                                    @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = UserServiceImpl.getUserIdByToken(token);
        if (userId == null) return Result.error("未登录");
        User user = userMapper.findById(userId);
        if (user == null || (!Integer.valueOf(1).equals(user.getRole()) && !Integer.valueOf(0).equals(user.getRole()))) {
            return Result.error("无权限调用 AI 生图");
        }

        if (apiKey == null || apiKey.trim().isEmpty()) {
            return Result.error("未配置百炼 API Key，请配置环境变量 BAILIAN_API_KEY");
        }

        String prompt = String.valueOf(params.getOrDefault("prompt", "")).trim();
        if (prompt.isEmpty()) {
            return Result.error("请输入图片描述");
        }
        String style = String.valueOf(params.getOrDefault("style", "realistic")).trim();
        String size = String.valueOf(params.getOrDefault("size", "1024*1024")).trim();

        String fullPrompt = "藏毯商品图，电商主图风格，高清，构图干净，适合商品展示，" +
                "避免水印与文字。风格：" + style + "。描述：" + prompt;

        JSONObject req = new JSONObject();
        req.put("model", model);
        JSONObject input = new JSONObject();
        input.put("prompt", fullPrompt);
        req.put("input", input);
        JSONObject parameters = new JSONObject();
        parameters.put("size", size);
        parameters.put("n", 1);
        req.put("parameters", parameters);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey.trim());
        // 百炼图像接口默认很多账号仅支持异步调用
        headers.set("X-DashScope-Async", "enable");

        HttpEntity<String> entity = new HttpEntity<>(req.toJSONString(), headers);
        ResponseEntity<String> response;
        try {
            response = restTemplate.postForEntity(endpoint, entity, String.class);
        } catch (Exception e) {
            return Result.error("百炼调用失败：" + e.getMessage());
        }

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            return Result.error("百炼返回异常：" + response.getStatusCodeValue());
        }

        // 先拿 task_id，再轮询查询任务状态
        String taskId = extractTaskId(response.getBody());
        if (taskId == null || taskId.trim().isEmpty()) {
            return Result.error("百炼返回异常：未获取到任务ID");
        }

        String imageUrl = pollTaskResult(taskId, apiKey.trim());
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return Result.error("生图任务超时或失败，请稍后重试");
        }

        try {
            String savedUrl = downloadToUploads(imageUrl);
            Map<String, Object> data = new HashMap<>();
            data.put("imageUrl", savedUrl);
            data.put("sourceUrl", imageUrl);
            data.put("prompt", fullPrompt);
            return Result.success("生成成功", data);
        } catch (Exception e) {
            return Result.error("图片保存失败：" + e.getMessage());
        }
    }

    private String extractTaskId(String body) {
        JSONObject obj = JSON.parseObject(body);
        JSONObject output = obj.getJSONObject("output");
        if (output == null) return null;
        return output.getString("task_id");
    }

    private String pollTaskResult(String taskId, String token) {
        String taskUrl = "https://dashscope.aliyuncs.com/api/v1/tasks/" + taskId;
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // 最多轮询约60秒
        for (int i = 0; i < 30; i++) {
            try {
                ResponseEntity<String> res = restTemplate.exchange(taskUrl, HttpMethod.GET, entity, String.class);
                if (!res.getStatusCode().is2xxSuccessful() || res.getBody() == null) {
                    continue;
                }
                JSONObject obj = JSON.parseObject(res.getBody());
                JSONObject output = obj.getJSONObject("output");
                if (output == null) continue;

                String status = output.getString("task_status");
                if ("SUCCEEDED".equalsIgnoreCase(status)) {
                    return extractImageUrl(res.getBody());
                }
                if ("FAILED".equalsIgnoreCase(status) || "CANCELED".equalsIgnoreCase(status)) {
                    return null;
                }

                Thread.sleep(2000L);
            } catch (Exception e) {
                try {
                    Thread.sleep(1500L);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
        }
        return null;
    }

    private String extractImageUrl(String body) {
        JSONObject obj = JSON.parseObject(body);
        JSONObject output = obj.getJSONObject("output");
        if (output == null) return null;

        JSONArray results = output.getJSONArray("results");
        if (results != null && !results.isEmpty()) {
            JSONObject first = results.getJSONObject(0);
            if (first != null) {
                String url = first.getString("url");
                if (url != null && !url.isEmpty()) return url;
            }
        }

        // 某些返回格式可能直接在 output.url
        String singleUrl = output.getString("url");
        if (singleUrl != null && !singleUrl.isEmpty()) return singleUrl;
        return null;
    }

    private String downloadToUploads(String imageUrl) throws Exception {
        File dir = new File(uploadPath);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new RuntimeException("上传目录创建失败");
        }

        String fileName = UUID.randomUUID().toString().replace("-", "") + ".png";
        File dest = new File(dir, fileName);

        try (InputStream in = new URL(imageUrl).openStream();
             FileOutputStream out = new FileOutputStream(dest)) {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
        }
        return "/uploads/" + fileName;
    }
}

