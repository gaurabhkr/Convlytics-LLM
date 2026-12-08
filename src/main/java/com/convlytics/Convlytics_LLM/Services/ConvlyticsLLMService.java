package com.convlytics.Convlytics_LLM.Services;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonNode;
import com.vladsch.flexmark.ext.emoji.EmojiExtension;
import com.vladsch.flexmark.ext.tables.TablesExtension;
import com.vladsch.flexmark.html.HtmlRenderer;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.data.MutableDataSet;

import reactor.core.publisher.Mono;

@Service
public class ConvlyticsLLMService {
	
	private final ChatClient conversationllmChatClient;
	private final ChatClient feedbackllmChatClient;
	private final DeepgramSTT speechtotext;
	private final DeepgramTTS texttospeech;
	private final ChatMemory chatmemory;
	
	private final Parser parser;
	private final HtmlRenderer renderer;
	private final MutableDataSet options;
	
	@Value("classpath:Preprompt")
	private Resource preprompt;
	
	@Value("classpath:FeedbackPreprompt")
	private Resource feedbackpreprompt;
	
	//Need to make them Concurrent
	private ConcurrentHashMap<String,String> model;
	private ConcurrentHashMap<String,HashSet<String>> low;
	private ConcurrentHashMap<String,HashSet<String>> mid;
	private ConcurrentHashMap<String,Long> totalword;
	private ConcurrentHashMap<String,StringBuilder> transcription;
	
	
	public ConvlyticsLLMService(@Qualifier("nvidia") OpenAiChatModel nvidiachatmodel,@Qualifier("recursiveflint") OpenAiChatModel recursiveflintchatmodel,
			ChatMemory redischatmemory,DeepgramTTS deepgramtts,DeepgramSTT deepgramstt) {
		
		
		this.conversationllmChatClient=ChatClient
				.builder(recursiveflintchatmodel)
				.defaultAdvisors(MessageChatMemoryAdvisor.builder(redischatmemory).build())
				.build();
		
		this.feedbackllmChatClient=ChatClient
				.builder(nvidiachatmodel)
				.build();
		
		this.texttospeech=deepgramtts;
		this.speechtotext=deepgramstt;
		this.chatmemory=redischatmemory;
		
		this.options=new MutableDataSet();
		this.options.set(Parser.EXTENSIONS,Arrays.asList(TablesExtension.create(),EmojiExtension.create()));
		this.parser=Parser.builder(options).build();
		this.renderer=HtmlRenderer.builder(options).build();
		
		this.model=new ConcurrentHashMap<>();
		this.low=new ConcurrentHashMap<>();
		this.mid=new ConcurrentHashMap<>();
		this.totalword=new ConcurrentHashMap<>();
		this.transcription=new ConcurrentHashMap<>();
		
	}
	
	//to initiallize all the variable
	private void init(String userid) {
		model.computeIfAbsent(userid,k->"aura-2-zeus-en");
		low.computeIfAbsent(userid,k->new HashSet<>());
		mid.computeIfAbsent(userid,k->new HashSet<>());
		totalword.computeIfAbsent(userid,k->(long)0);
		transcription.computeIfAbsent(userid,k->new StringBuilder("Conversation:-"));
	}
	
	//Need to add short memory (used in llmusercoversation)
	public String llmresponse(String message,String userid) {
		init(userid);
		String response;
		response=conversationllmChatClient
				.prompt()
				.system(preprompt)
				.user(message)
				.advisors(context->context.param(ChatMemory.CONVERSATION_ID,userid))
				.call().content();
		
		if(!response.isEmpty()) {response=response.replaceAll( "([*_`\\[\\](){}+\\-.!#])"," ");};
		
		recordConverstationTranscription(message, response,userid);
		
		System.out.println("llmresponse working");
		
		return response;
	}
	
	//(used in llmusercoversation)
	public Mono<ResponseEntity<byte[]>> texttospeech(String text,String userid){
		init(userid);
		System.out.println("Text to speech is working");
		return texttospeech.synthesizeAudio(text, this.model.get(userid))
							.map(audioBytes -> ResponseEntity.ok()							
							.header(HttpHeaders.CONTENT_TYPE,MediaType.APPLICATION_OCTET_STREAM_VALUE)
							.header(HttpHeaders.CONTENT_DISPOSITION ,"attachment; filename=\"speech.mp3\"")
							.body(audioBytes));
									
	}
	
	//It converts into text and also update the variable using extractwordconfidence (used in llmusercoversation)
	public String speechtotext(MultipartFile file,String userid){
		init(userid);
		
		//orginal Json Node
		JsonNode responsejson=speechtotext.transcribeaudio(file);
		JsonNode response=responsejson.path("results")
									.path("channels").path(0)
									.path("alternatives").path(0);
		System.out.println(response.path("transcript").asText());
		try{extractWordConfidence(response,userid);}catch(Exception e){};
		
		return response.path("transcript").asText();
		
	}
	
	//main workflow where three methods is getting use
	public  Mono<ResponseEntity<byte[]>> llmuserconversation(MultipartFile useraudio,String userid) {
		init(userid);
		try{String speechresponse=speechtotext(useraudio,userid);
			String llmresponse=llmresponse(speechresponse,userid); 
			return texttospeech(llmresponse,userid);}
		
		catch(Exception e){return texttospeech("Is your device working  ahh, You didn't give any response ",userid);}
	}
	
	//Used to give llm feedback response on overall conversation (replace userid with seesionid)
	public String FeedbackResponse(String  userid) {
		init(userid);
		String response=feedbackllmChatClient
				.prompt()
				.system(feedbackpreprompt)
				.user(this.transcription.get(userid).toString())
				.call().content();

		response=this.renderer.render(this.parser.parse(response));
		System.out.println("llm-final:"+response);
		return response;
	}
	
	//Score Section

	public List<String> LowScoreWords(String userid){
		init(userid);
		List<String> lowscorewords=new ArrayList<>();
		for(var words: low.get(userid)) {lowscorewords.add(words);}
		return lowscorewords;
	}
	
	
	public List<String> MidScoreWords(String userid){
		init(userid);
		List<String> midscorewords=new ArrayList<>();
		for(var words: mid.get(userid)) {midscorewords.add(words);}
		return midscorewords;
	}
	
	//a=(total-mid-low)/total *100 it gives percentag 
	public int WordScore(String userid) {
		init(userid);
		long a;
		long low_words=(int)low.get(userid).size();
		long mid_words=(int)mid.get(userid).size();
		long total_words=totalword.get(userid);
		
		if(total_words==0) {return 0;}
		
		a=( (total_words-low_words+mid_words) / total_words )*100;
		
		return (int)a;
	}
	

	private void extractWordConfidence(JsonNode response,String userid) {
		init(userid);
		//access words node in json
		response=response.path("words");
		long total_word=totalword.get(userid);
		
		for(JsonNode a:response) {
			Double score=a.path("confidence").asDouble();	
			String word=a.path("word").asText();
			total_word++;
			if(score<0.6) {this.low.get(userid).add(word);}	
			if(score>=0.6 && score<=0.8) {this.mid.get(userid).add(word);}
		}
		
		totalword.put(userid,total_word);
		
		System.out.println("Word Score: Working");
	}
	
	
	
	//Other feature Section
	
	//used to rest all varibles
	public void clear(String userid) {
		init(userid);
		if(mid.contains(userid)) {  this.mid.get(userid).clear();}
		if(low.contains(userid)) {this.low.get(userid).clear();}
		if(totalword.contains(userid)) {this.totalword.put(userid,(long)0);}
		
		this.transcription.computeIfAbsent(userid,k->new StringBuilder("Coversation-") );
		newchat(userid);
	}

	public void selectmodel(String model,String userid) {init(userid); this.model.put(userid,model);}
	
	public String ConverstaionTranscription(String userid) {init(userid); return this.transcription.get(userid).toString();}
		
	public Long totalword(String userid) {init(userid); return this.totalword.get(userid);}
	
	//clear the prev conversation memory
	public String newchat(String userid) {init(userid); this.chatmemory.clear(userid);return "Chat Cleared";}
	
	public void recordConverstationTranscription(String user_response,String llm_response,String userid) {
		init(userid);
		this.transcription.get(userid).append("\nUser:"+user_response);
		this.transcription.get(userid).append("\nInterviewer:"+llm_response);
	}

// All instance Variable start to store information using llmuserconversation method, other giv 0 on api call
}
