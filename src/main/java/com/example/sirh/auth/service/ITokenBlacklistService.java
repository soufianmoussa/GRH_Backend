package com.example.sirh.auth.service;

public interface ITokenBlacklistService {

    void blacklist(String token);

    boolean isBlacklisted(String token);
}
