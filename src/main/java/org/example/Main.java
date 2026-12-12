package org.example;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import java.util.Scanner;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;



public class Main {
    static void main(String[] args)throws Exception {
        // 造模型：填入地址/密钥/模型名 → 输出一个能对话的 model 对象
        var model = OpenAiChatModel.builder()
                .baseUrl("https://api.deepseek.com")
                .apiKey(System.getenv("DEEPSEEK_API_KEY"))
                .modelName("deepseek-chat")
                .build();

        var memory = MessageWindowChatMemory.builder()
                .maxMessages(10)
                .build();

        // 造助手：输入 model + 工具类 → 输出一个带手脚的 assistant
        Assistant assistant = AiServices.builder(Assistant.class)
                .chatModel(model)
                .tools(new WeatherTools())
                //.chatMemory(memory)
                .build();

        Scanner scanner = new Scanner(System.in);
        Path file = Path.of("facts.txt");
        String facts = Files.exists(file)
                ? Files.readString(file)
                : "";

        Path logFile = Path.of("chat_log.txt");

        while (true) {

            System.out.print("你想问什么？（输入 退出 结束）：");
            String question = scanner.nextLine();                     // 空1：读你敲的那一行

            if (question.equals("退出")) {
                break;
            }
            if (question.equals("清空记忆")) {
                facts = "";
                Files.writeString(file, facts);
                System.out.println("记忆已清空");
                continue;
            }
            // 提问：输入一句话 → 输出最终答案字符串
            String prompt = "已知事实：\n" + facts + "\n\n用户：" + question;
            String answer = assistant.chat(prompt);
            String log = "用户：" + question + "\n助手：" + answer + "\n\n";
            Files.writeString(logFile, log, StandardOpenOption.CREATE, StandardOpenOption.APPEND);

            System.out.println(answer);

            String compressPrompt = "把下面的内容整理成事实清单，每行一条，"
                    + "只保留长期有用的信息（姓名、偏好），去掉寒暄和临时问题。"
                    + "只输出清单本身。\n"
                    + "旧清单：" + facts + "\n"
                    + "用户：" + question + "\n"
                    + "助手：" + answer;
            facts = model.chat(compressPrompt);
            Files.writeString(file, facts);

        }
    }
}