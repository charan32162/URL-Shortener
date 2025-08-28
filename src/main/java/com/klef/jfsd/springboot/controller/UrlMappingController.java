package com.klef.jfsd.springboot.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.klef.jfsd.springboot.dto.ClickEventDTO;
import com.klef.jfsd.springboot.dto.UrlMappingDTO;
import com.klef.jfsd.springboot.model.User;
import com.klef.jfsd.springboot.service.UrlMappingService;
import com.klef.jfsd.springboot.service.UserService;

import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/api/url/")
public class UrlMappingController {
	
	private UrlMappingService urlMappingService;
	private UserService userService;
	
	@PostMapping("shortener")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<?>createShortUrl(@RequestBody Map<String, String>request, Principal principal){
		String originalUrl = request.get("originalurl");
		User user = userService.findByUsername(principal.getName());
		UrlMappingDTO urlMappingDTO = urlMappingService.createShortUrl(originalUrl, user);
		return ResponseEntity.ok(urlMappingDTO);
		
	}
	@PreAuthorize("hasRole('USER')")
	@GetMapping("myurls")
	public ResponseEntity<List<UrlMappingDTO>> getUserUrls(Principal principal){
		User user = userService.findByUsername(principal.getName());
		List<UrlMappingDTO> urls = urlMappingService.getUrlsByUser(user);
		return ResponseEntity.ok(urls);		
	}
	@GetMapping("/analytics/{shortUrl}")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<List<ClickEventDTO>>getUrlAnalytics(@PathVariable String shortUrl , @RequestParam("startDate") String startDate , @RequestParam("endDate") String endDate){
		DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
		LocalDateTime start = LocalDateTime.parse(startDate, formatter);
		LocalDateTime end = LocalDateTime.parse(endDate, formatter);
		 List<ClickEventDTO> clickEventDTOS= urlMappingService.getClickEventsByDate(shortUrl, start, end);
		return ResponseEntity.ok(clickEventDTOS);
		
	}
	@GetMapping("/totalClicks")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<Map<LocalDate, Long>> getTotalClicks(
	        Principal principal,
	        @RequestParam("startDate") String startDate,
	        @RequestParam("endDate") String endDate) {
	    try {
	        LocalDate start = LocalDate.parse(startDate); 
	        LocalDate end = LocalDate.parse(endDate);
	        User user = userService.findByUsername(principal.getName());
	        if (user == null) {
	            return ResponseEntity.badRequest().build();
	        }
	        Map<LocalDate, Long> totalClicks = urlMappingService.getTotalClicksByUserAndDate(user, start, end);
	        return ResponseEntity.ok(totalClicks);
	    } catch (Exception e) {
	        e.printStackTrace(); 
	        return ResponseEntity.internalServerError().build();
	    }
	}


}
