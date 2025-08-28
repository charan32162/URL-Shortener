package com.klef.jfsd.springboot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.jfsd.springboot.model.UrlMapping;
import com.klef.jfsd.springboot.model.User;

@Repository
public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long>{

	List<UrlMapping>findByUser(User user);
	UrlMapping findByShortUrl(String shortUrl);
	UrlMapping findByOriginalUrl(String originalUrl);
}
