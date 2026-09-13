package com.convlytics.Convlytics_LLM.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.convlytics.Convlytics_LLM.Services.ConvlyticsLLMService;

import reactor.core.publisher.Mono;


@Controller
@RequestMapping("/api")
public class ConvolyticsLLMController {

  
	@Autowired
	private ConvlyticsLLMService llmservice;
	
	//only for testing
	@GetMapping("/llm/{message}")
	public ResponseEntity<String> llmresponse(@PathVariable String message,Authentication auth) {		
		return ResponseEntity.ok(llmservice.llmresponse(message,auth.getName()));
	}
		
	
	//only for testing
	@PostMapping("/text-to-speech")
	public Mono<ResponseEntity<byte[]>> texttospeech(@RequestParam("text")  String text,Authentication auth){
		return llmservice.texttospeech(text,auth.getName());
	}
	
	//only for testing
	@PostMapping("/speech-to-text")
	public ResponseEntity<String> speechtotext(@RequestParam("audio") MultipartFile file,Authentication auth){
		return ResponseEntity.ok(llmservice.speechtotext(file,auth.getName()));
		
	}
	
	//main workflow
	@PostMapping("/llm-conversation")
	private  Mono<ResponseEntity<byte[]>> llmuserconversation(@RequestParam("user-audio") MultipartFile useraudio,Authentication auth) {
		return llmservice.llmuserconversation(useraudio,auth.getName());
	}
	
	
	//Give feedback llm response before file clear
	@GetMapping("/llm-final-trascription")
	private ResponseEntity<String> gettranscriptionandrest(Authentication auth){
		return ResponseEntity.ok(llmservice.FeedbackResponse(auth.getName()));
	}
	
	//When meeting will over(used to restart or end meeting)
	@GetMapping("/files/clear")
	private ResponseEntity<String> clear(Authentication auth) {
		llmservice.clear(auth.getName());
		return ResponseEntity.ok("File Cleared");
	}
		
	
	
	//change it to post or checking in the list of models so that selected model can be enetered if sending from api 
	@GetMapping("/model/{model}")
	private void selectmodel(@PathVariable String model,Authentication auth) {
		llmservice.selectmodel(model,auth.getName());
	}

	
	//When meeting will over before clear file(return list<string> of lowwrods
	@GetMapping("/low-words")
	private ResponseEntity<List<String>> LowScoreWords(Authentication auth){
		return ResponseEntity.ok(llmservice.LowScoreWords(auth.getName()));
	}
	
	//When meeting will over before clear file(return list<string> of midwords)
	@GetMapping("/mid-words")
	private ResponseEntity<List<String>> HighScoreWords(Authentication auth){
		System.out.println("/api/mid-words: Working");
		return ResponseEntity.ok(llmservice.MidScoreWords(auth.getName()));
	}
	
	
	
	//When meeting will over before file cleared(return int wordscore)
	@GetMapping("/word-score")
	private ResponseEntity<Integer> wordscore(Authentication auth) {
		return ResponseEntity.ok(llmservice.WordScore(auth.getName()));
	}
	
	
	//give Conversation Transcription used before file clear
	@GetMapping("/conversation-transcription")
	private ResponseEntity<String> conversationtranscriptio(Authentication auth){
		System.out.println("/conversation-transcription: Working");
		return ResponseEntity.ok(llmservice.ConverstaionTranscription(auth.getName()));
	}
	
	//need to change to int if json do error
	@GetMapping("/total-word")
	private ResponseEntity<Long> totalword(Authentication auth){
		return ResponseEntity.ok(llmservice.totalword(auth.getName()));
	}
	
	@GetMapping("/newchat")
	private ResponseEntity<String> newchat(Authentication auth){
		return ResponseEntity.ok(llmservice.newchat(auth.getName()));
	}
	
}
