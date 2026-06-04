package com.examples.DIDemo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MyConfig {
	
	@Bean
	public Address address() {
		
		Address obj=new Address();
		obj.setCity("vijayawada");
		
		return obj;
	}

	
	@Bean
	public Student student() {
		return new Student("123","chinna",address());
	}
}


