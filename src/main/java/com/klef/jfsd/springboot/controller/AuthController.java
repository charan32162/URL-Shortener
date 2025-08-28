package com.klef.jfsd.springboot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.jfsd.springboot.dto.LoginRequest;
import com.klef.jfsd.springboot.dto.RegisterRequest;
import com.klef.jfsd.springboot.service.UserService;

@RestController
@RequestMapping("/api/auth")
public class AuthController{
	
	@Autowired
	private UserService userService;
	
	@PostMapping("/public/register")
	public ResponseEntity<?>registerUser(@RequestBody RegisterRequest registerRequest){
		return ResponseEntity.ok(userService.registerUser(registerRequest));
	}

	@PostMapping("/public/login")
	public ResponseEntity<?>loginUser(@RequestBody LoginRequest loginRequest){
		return ResponseEntity.ok(userService.authenticateUser(loginRequest));
	}
}
