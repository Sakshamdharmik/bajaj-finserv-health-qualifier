package com.bajajfinserv.healthqualifier.listener;

import com.bajajfinserv.healthqualifier.service.HealthQualifierService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ApplicationStartupListener {
    
    private static final Logger logger = LoggerFactory.getLogger(ApplicationStartupListener.class);
    
    @Autowired
    private HealthQualifierService healthQualifierService;
    
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        logger.info("Application is ready. Starting Health Qualifier process...");
        try {
            healthQualifierService.processHealthQualifier();
        } catch (Exception e) {
            logger.error("Failed to process Health Qualifier on startup: ", e);
        }
    }
}
