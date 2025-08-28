package com.klef.jfsd.springboot.dto;

import java.util.Set;

import lombok.Data;

@Data
public class RegisterRequest {

	private String username;
	private String password;
	private Set<String>role;
	private String email;
}
