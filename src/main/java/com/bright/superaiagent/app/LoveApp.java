package com.bright.superaiagent.app;

import com.bright.superaiagent.advisor.MyLoggerAdvisor;
import com.bright.superaiagent.advisor.ReReadingAdvisor;
import com.bright.superaiagent.chatmemory.FileBasedChatMemory;
import com.bright.superaiagent.rag.LoveAppRagCustomAdvisorFactory;
import com.bright.superaiagent.rag.QueryRewriter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.aot.generate.InMemoryGeneratedFiles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class LoveApp {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，" +
            "告知用户可倾诉恋爱难题。围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。引导用户详述事情经过、" +
            "对方反应及自身想法，以便给出专属解决方案。";

    public LoveApp(ChatModel dashscopeChatModel) {
        //基于文件的会话记忆
        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);

        //初始化基于内存的对话记忆
//        ChatMemory chatMemory = MessageWindowChatMemory.builder()
//                .chatMemoryRepository(new InMemoryChatMemoryRepository())
//                .maxMessages(10)
//                .build();

        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        SimpleLoggerAdvisor.builder().build(),
//
                        MyLoggerAdvisor.builder()
                                .order(100)
                                .build()
//                        new ReReadingAdvisor()
                        )
                .build();
    }
    /*
    * */
    public String doChat(String userPrompt, String chatId){
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(userPrompt)
                .advisors(a -> a.param(
                        ChatMemory.CONVERSATION_ID,
                        chatId)
                )
                .call()
                .chatResponse();

        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}",  content);
        return content;
    }

    record LoveReport(String title, List<String> suggestions){

    }
/*
*AI 恋爱报告功能
* 结构化输出
*
*
* */
    public LoveReport doChatWithReport(String userPrompt, String chatId){
        LoveReport loveReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成恋爱结果，标题为{用户名}的恋爱报告，内容为建议列表，建议不得少于三条")
                .user(userPrompt)
                .advisors(a -> a.param(
                        ChatMemory.CONVERSATION_ID,
                        chatId)
                )
                .call()
                .entity(LoveReport.class);

        log.info("loveReport: {}",  loveReport);
        return loveReport;
    }

    @Resource
    private Advisor loveAppRagCloudAdvisor;

    @Resource
    private VectorStore pgVectorVectorStore;

    @Resource
    private QueryRewriter queryRewriter;
    //AI 恋爱知识库问答功能
    @Resource
    private VectorStore loveAppVectorStore;
    //和RAG知识库对话
    public String doChatWithRag(String message, String chatId){
        String rewrittenMessage = queryRewriter.doQueryRewrite(message);


        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(a -> a.param(
                                ChatMemory.CONVERSATION_ID,
                                chatId)
                )
                //基于内存的RAG
//                .advisors(QuestionAnswerAdvisor.builder(loveAppVectorStore).build())
                //基于在线的知识库
//                .advisors(loveAppRagCloudAdvisor)
                //基于PG向量数据库的RAG
//                .advisors(QuestionAnswerAdvisor.builder(pgVectorVectorStore).build())
                .advisors(LoveAppRagCustomAdvisorFactory.createLoveAppRagCustomAdvisor(pgVectorVectorStore,"已婚"))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}",  content);
        return content;
    }

    //AI工具调用
    @Resource
    private ToolCallback[] allTools;
    /**
     * AI 恋爱报告功能（支持调用工具）
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithTools(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
//                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(allTools)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    //AI工具调用
    @Resource
    private ToolCallbackProvider toolCallbackProvider;
    /**
     * AI 恋爱报告功能（支持调用MCP）
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithMCP(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
//                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(toolCallbackProvider)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

}
