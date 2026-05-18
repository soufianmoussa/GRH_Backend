package com.example.sirh.modules.auth.service;

public interface ITokenBlacklistService {

    void blacklist(String token);

    boolean isBlacklisted(String token);
}
