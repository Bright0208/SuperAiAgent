package com.bright.imagesearchmcpserver.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class ImageSearchTool {

    @Value("${image-search.api-key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    @Tool(description = "Search images from web")
    public String searchImage(
            @ToolParam(description = "Search query keyword")
            String query) {

        try {
            return restClient.post()
                    .uri("https://qianfan.baidubce.com/v2/ai_search/web_search")
                    .headers(headers -> headers.setBearerAuth(apiKey))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "messages", List.of(
                                    Map.of(
                                            "role", "user",
                                            "content", query
                                    )
                            ),
                            "search_source", "baidu_search_v2",
                            "edition", "standard",
                            "resource_type_filter", List.of(
                                    Map.of("type", "web", "top_k", 0),
                                    Map.of("type", "image", "top_k", 5),
                                    Map.of("type", "video", "top_k", 0),
                                    Map.of("type", "aladdin", "top_k", 0)
                            )
                    ))
                    .retrieve()
                    .body(String.class);

        } catch (Exception e) {
            return "图片搜索失败：" + e.getMessage();
        }
    }
}