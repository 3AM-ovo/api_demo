package org.example;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;

public class Main {
    public static void main(String[] args) {
        // 造模型：填入地址/密钥/模型名 → 输出一个能对话的 model 对象
        var model = OpenAiChatModel.builder()
                .baseUrl("https://api.deepseek.com")
                .apiKey(System.getenv("DEEPSEEK_API_KEY"))
                .modelName("deepseek-chat")
                .build();

        // 造助手：输入 model + 工具类 → 输出一个带手脚的 assistant
        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(model)
                .tools(new WeatherTools())
                .build();

        // 提问：输入一句话 → 输出最终答案字符串
        String answer = assistant.chat("北京今天天气怎么样");
        System.out.println(answer);
    }
}
