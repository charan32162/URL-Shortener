package com.klef.jfsd.springboot.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.jfsd.springboot.dto.ClickEventDTO;
import com.klef.jfsd.springboot.dto.UrlMappingDTO;
import com.klef.jfsd.springboot.model.ClickEvent;
import com.klef.jfsd.springboot.model.UrlMapping;
import com.klef.jfsd.springboot.model.User;
import com.klef.jfsd.springboot.repository.ClickEventRepository;
import com.klef.jfsd.springboot.repository.UrlMappingRepository;

@Service
public class UrlMappingService {
	
	@Autowired
	private UrlMappingRepository urlMappingRepository;
	@Autowired
	private ClickEventRepository clickEventRepository;

	public UrlMappingDTO createShortUrl(String originalUrl, User user) {
		String shortUrl = generateShortUrl();
		UrlMapping urlMapping = new UrlMapping();
		urlMapping.setOriginalUrl(originalUrl);
		urlMapping.setCreatedDate(LocalDateTime.now());
		urlMapping.setUser(user);
		urlMapping.setShortUrl(shortUrl);
	     UrlMapping savedUrlMapping= urlMappingRepository.save(urlMapping);
		return convertToDTO( savedUrlMapping);
		
		
	}

	public UrlMappingDTO convertToDTO(UrlMapping urlMapping) {
		UrlMappingDTO urlMappingDTO = new UrlMappingDTO();
		urlMappingDTO.setId(urlMapping.getId());
		urlMappingDTO.setOriginalUrl(urlMapping.getOriginalUrl());
		urlMappingDTO.setClickCount(urlMapping.getClickCount());
		urlMappingDTO.setCreatedDate(urlMapping.getCreatedDate());
		urlMappingDTO.setUsername(urlMapping.getUser().getUsername());
		urlMappingDTO.setShortUrl(urlMapping.getShortUrl());
		return urlMappingDTO;
	}
	private String generateShortUrl() {
		String Characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
		StringBuilder sb = new StringBuilder(8);
		Random random = new Random();
		for(int i = 0; i<8; i++) {
			sb.append(Characters.charAt(random.nextInt(Characters.length())));
		}
		return sb.toString();
	}

	public  List<UrlMappingDTO> getUrlsByUser(User user) {
		return urlMappingRepository.findByUser(user).stream()
				.map(this:: convertToDTO).toList();
	}
	public List<ClickEventDTO>getClickEventsByDate( String shortUrl,LocalDateTime start,LocalDateTime end){
		UrlMapping urlMapping = urlMappingRepository.findByShortUrl(shortUrl);
		if(urlMapping!= null) {
			return clickEventRepository.findByUrlMappingAndClickDateBetween(urlMapping, start, end)
					.stream().collect(Collectors.groupingBy(click -> click.getClickDate().toLocalDate(),Collectors.counting()))
					.entrySet().stream().map(entry ->{
						ClickEventDTO clickEventDTO = new ClickEventDTO();
						clickEventDTO.setClickDate(entry.getKey());
						clickEventDTO.setCount(entry.getValue());
						return clickEventDTO;
					}).collect(Collectors.toList());
			
		}
		return null;
	}
	public Map<LocalDate, Long> getTotalClicksByUserAndDate(User user, LocalDate start, LocalDate end) {
	    List<UrlMapping> urlMappings = urlMappingRepository.findByUser(user);

	    LocalDateTime startDateTime = start.atStartOfDay();
	    LocalDateTime endDateTime = end.plusDays(1).atStartOfDay(); 

	    List<ClickEvent> clickEvents = clickEventRepository
	        .findByUrlMappingInAndClickDateBetween(urlMappings, startDateTime, endDateTime);

	    return clickEvents.stream()
	        .collect(Collectors.groupingBy(
	            click -> click.getClickDate().toLocalDate(), 
	            Collectors.counting()
	        ));
	}
public UrlMapping getOriginalUrl(String shortUrl) {
	UrlMapping urlMapping =  urlMappingRepository.findByShortUrl(shortUrl);
	if(urlMapping!= null) {
		urlMapping.setClickCount(urlMapping.getClickCount()+1);
		urlMappingRepository.save(urlMapping);
	
	ClickEvent clickEvent = new ClickEvent();
	clickEvent.setClickDate(LocalDateTime.now());
	clickEvent.setUrlMapping(urlMapping);
	clickEventRepository.save(clickEvent);
	}
	
	return urlMapping;
}
	

}
