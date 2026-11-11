package com.convlytics.Convlytics_LLM.Configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class ConvlyticsLLMUserConfig {
	
	@Value("${u1}")
	String username1;
	@Value("${p1}")
	String password1;
	@Value("${u2}")
	String username2;
	@Value("${p2}")
	String password2;
	
	@Bean
	public UserDetailsService userDetailsService(PasswordEncoder encoder) {
		UserDetails admin= User.builder()
				.username(username1)
				.password(encoder.encode(password1))
				.build();
		
		UserDetails user= User.builder()
				.username(username2)
				.password(encoder.encode(password2))
				.build();
		return new InMemoryUserDetailsManager(admin,user);
	}
}
