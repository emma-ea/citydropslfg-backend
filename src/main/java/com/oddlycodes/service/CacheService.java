/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.Startup;
import jakarta.inject.Inject;
import static java.util.concurrent.TimeUnit.MINUTES;
import java.util.logging.Logger;
import javax.cache.Cache;
import javax.cache.CacheManager;
import javax.cache.configuration.MutableConfiguration;
import javax.cache.expiry.CreatedExpiryPolicy;
import javax.cache.expiry.Duration;
import javax.cache.spi.CachingProvider;

/**
 *
 * @author root
 */
@ApplicationScoped
public class CacheService {

    @Inject
    private CacheManager cacheManager;

    @Inject
    private CachingProvider cachingProvider;
    
    @Inject
    private Logger logger;
    
    private static final String CACHE = "citydrop-lfg-cache";

    public void initCache(@Observes Startup event) {
        if (cacheManager.getCache(CACHE, String.class, String.class) != null) {
            return;
        }
        MutableConfiguration<String, String> config = new MutableConfiguration<String, String>()
                .setTypes(String.class, String.class)
                .setStatisticsEnabled(true)
                .setExpiryPolicyFactory(CreatedExpiryPolicy.factoryOf(new Duration(MINUTES, 10)));
        cacheManager.createCache(CACHE, config);
    }

    public void put(String key, String value) {
        cacheManager.getCache(CACHE, String.class, String.class).put(key, value);
        logger.info("CacheService.put >>>>>>>>> " + key);
    }

    public String get(String key) {
        logger.info("CacheService.get >>>>>>>>> " + key);
        return cacheManager.getCache(CACHE, String.class, String.class).get(key);
    }

    public void remove(String key) {
        cacheManager.getCache(CACHE, String.class, String.class).remove(key);
        logger.info("CacheService.remove >>>>>>>>> " + key);
    }

}
