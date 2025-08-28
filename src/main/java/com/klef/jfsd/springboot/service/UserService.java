package com.klef.jfsd.springboot.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.klef.jfsd.springboot.dto.LoginRequest;
import com.klef.jfsd.springboot.dto.RegisterRequest;
import com.klef.jfsd.springboot.model.User;
import com.klef.jfsd.springboot.repository.UserRepository;
import com.klef.jfsd.springboot.security.jwt.JwtAuthenticationResponse;
import com.klef.jfsd.springboot.security.jwt.JwtUtils;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserService {
	
	private  UserRepository userRepository;
	
	private PasswordEncoder passwordEncoder;
	
	
	private AuthenticationManager authenticationManager;
	

	private JwtUtils jwtUtils;
	public User registerUser(RegisterRequest registerRequest){
		User user = new User();
		user.setUsername(registerRequest.getUsername());
		user.setEmail(registerRequest.getEmail());
		user.setRole("ROLE_USER");
		user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
		return userRepository.save(user);
	}
	public JwtAuthenticationResponse authenticateUser(LoginRequest loginRequest) {
		Authentication authentication  = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
		SecurityContextHolder.getContext().setAuthentication(authentication);
		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
		String jwt = jwtUtils.generateToken(userDetails);
		return new JwtAuthenticationResponse(jwt);
	}
	public User findByUsername(String name) {
		User user = userRepository.findByUsername(name).orElseThrow(()-> new UsernameNotFoundException("user doesnt exists"));
		return user;
		
	}

}
