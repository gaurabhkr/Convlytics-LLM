package com.convlytics.Convlytics_LLM.Configuration;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.model.openai.autoconfigure.OpenAiConnectionProperties;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConvolyticsLLMConfiguration {
		
	private String OPENAI_API_KEY;
	private String OPENAI_BASE_URL;

	@Value("${conversation.model}")
	private String conversationModel;

	@Value("${feedback.model}")
	private String feedbackModel;
	
	
	public ConvolyticsLLMConfiguration(OpenAiConnectionProperties  con) {
		this.OPENAI_API_KEY=con.getApiKey(); this.OPENAI_BASE_URL=con.getBaseUrl();
	}
	
	@Bean
	@Qualifier("nvidia")
	public OpenAiChatModel nvidiachatmodel() {
		var options=OpenAiChatOptions.builder().model(feedbackModel).build();
		var openaiapi=OpenAiApi.builder().apiKey(OPENAI_API_KEY).baseUrl(OPENAI_BASE_URL).build();
		return  OpenAiChatModel.builder()
				.defaultOptions(options).openAiApi(openaiapi)
				.build(); 
	}
	
	@Bean
	@Qualifier("recursiveflint")
	public OpenAiChatModel northcodechatmodel() {
		
		var options=OpenAiChatOptions.builder().model(conversationModel).build();
		
		var openaiapi=OpenAiApi.builder().apiKey(OPENAI_API_KEY).baseUrl(OPENAI_BASE_URL).build();
		
		return  OpenAiChatModel.builder()
				.defaultOptions(options).openAiApi(openaiapi)
				.build(); 
	}
	
	@Bean
	public ChatMemory redisChatMemory(RedisChatMemoryRepository redisrepo) {
		return MessageWindowChatMemory.builder()
				.chatMemoryRepository(redisrepo)
				.maxMessages(10)
				.build();
	}
	
}
