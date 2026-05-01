package com.ap.repository.impl;

import com.ap.model.AccessToken;
import com.ap.repository.AccessTokenRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory implementation of AccessTokenRepository.
 * Uses ConcurrentHashMap for thread-safe operations.
 */
public class InMemoryAccessTokenRepository implements AccessTokenRepository {
    
    private final Map<String, AccessToken> accessTokenMapping;
    
    /**
     * Creates a new in-memory access token repository.
     */
    public InMemoryAccessTokenRepository() {
        this.accessTokenMapping = new ConcurrentHashMap<>();
    }
    
    @Override
    public void save(AccessToken accessToken) {
        accessTokenMapping.put(accessToken.getCode(), accessToken);
    }
    
    @Override
    public AccessToken findByCode(String tokenCode) {
        return accessTokenMapping.get(tokenCode);
    }
    
    @Override
    public boolean removeByCode(String tokenCode) {
        return accessTokenMapping.remove(tokenCode) != null;
    }
    
    @Override
    public List<AccessToken> findAll() {
        return new ArrayList<>(accessTokenMapping.values());
    }
    
    @Override
    public List<AccessToken> findExpired() {
        return accessTokenMapping.values().stream()
                .filter(AccessToken::isExpired)
                .toList();
    }
    
    @Override
    public int getActiveTokenCount() {
        return (int) accessTokenMapping.values().stream()
                .filter(token -> !token.isExpired())
                .count();
    }
    
    @Override
    public boolean existsByCode(String tokenCode) {
        return accessTokenMapping.containsKey(tokenCode);
    }
    
    @Override
    public void clearAll() {
        accessTokenMapping.clear();
    }
}
