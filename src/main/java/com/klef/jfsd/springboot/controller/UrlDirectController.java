package com.klef.jfsd.springboot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.klef.jfsd.springboot.model.UrlMapping;
import com.klef.jfsd.springboot.service.UrlMappingService;

@RestController
public class UrlDirectController {

	@Autowired
	private UrlMappingService urlMappingService;
	
	@GetMapping("/{shortUrl}")
	//@PreAuthorize("hasRole('USER')")
	public ResponseEntity<Void>redirect(@PathVariable String shortUrl){
		UrlMapping urlMapping =urlMappingService.getOriginalUrl( shortUrl); 
		if(urlMapping!= null) {
			HttpHeaders httpHeaders = new HttpHeaders();
			httpHeaders.add("Location", urlMapping.getOriginalUrl());
			return ResponseEntity.status(302).headers(httpHeaders).build();
		}
		else
			return ResponseEntity.notFound().build();
			
	}
}
