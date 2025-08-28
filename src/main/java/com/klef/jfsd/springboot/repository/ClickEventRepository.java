package com.klef.jfsd.springboot.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.jfsd.springboot.model.ClickEvent;
import com.klef.jfsd.springboot.model.UrlMapping;

@Repository
public interface ClickEventRepository extends JpaRepository<ClickEvent, Long>{
  
	List<ClickEvent> findByUrlMappingInAndClickDateBetween(List<UrlMapping> urlMapping, LocalDateTime start, LocalDateTime end);
	
	List<ClickEvent>findByUrlMappingAndClickDateBetween(UrlMapping mapping ,  LocalDateTime start , LocalDateTime end);
}
