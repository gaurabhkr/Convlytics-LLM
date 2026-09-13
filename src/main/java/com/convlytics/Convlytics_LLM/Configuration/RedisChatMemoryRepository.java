package com.convlytics.Convlytics_LLM.Configuration;

import java.time.Duration;
import java.util.List;

import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class RedisChatMemoryRepository implements ChatMemoryRepository{
	private static final String KEY_PREFIX="chat:memory:";
	private static final Duration TTL=Duration.ofHours(24);
	
	private final StringRedisTemplate redis;
	private final ObjectMapper objectmapper;
	
	public RedisChatMemoryRepository(ObjectMapper objectmapper,StringRedisTemplate redis) {
		this.objectmapper=objectmapper;
		this.redis=redis;
	}
	
	private record StoredMessage(String type,String text) {}
	
	@Override
	public List<String> findConversationIds() {
		var keys=redis.keys(KEY_PREFIX+"*");
		if(keys==null) {return List.of();}
		return keys.stream()
				.map(k->k.substring(KEY_PREFIX.length()))
				.toList();
	}
	
	@Override
	public List<Message> findByConversationId(String conversationId) {
		
		List<String> raw=redis.opsForList().range(KEY_PREFIX+conversationId, 0, -1);
		
		if(raw==null||raw.isEmpty()) {return List.of();}
		
		return raw.stream().map(this::toMessage).toList();
	}
	
	@Override
	public void saveAll(String conversationId, List<Message> messages) {
		String key=KEY_PREFIX+conversationId;
		redis.delete(key);
		messages.forEach(m->redis.opsForList().rightPush(key, fromMessage(m)));
		redis.expire(key, TTL);
		
	}
	@Override
	public void deleteByConversationId(String conversationId) {
		redis.delete(KEY_PREFIX+conversationId);
		
	}
	
	private String fromMessage(Message m) {
		try {
			return objectmapper.writeValueAsString(
					new StoredMessage(m.getMessageType().name(),m.getText() ));
		}
		catch(Exception e) {
			throw new IllegalStateException("Failed to seriallize message",e);
		}
	}
	
	private Message toMessage(String json) {
		try {
			StoredMessage sm=objectmapper.readValue(json, StoredMessage.class);
			return switch(org.springframework.ai.chat.messages.MessageType.valueOf(sm.type())) {
			case USER->new UserMessage(sm.text());
			case ASSISTANT->new AssistantMessage(sm.text());
			case SYSTEM->new SystemMessage(sm.text());
			case TOOL->new AssistantMessage(sm.text());
			};
		}
		catch(Exception e) {
			throw new IllegalStateException("Failed to deserialize message",e);
		}
	}
}
