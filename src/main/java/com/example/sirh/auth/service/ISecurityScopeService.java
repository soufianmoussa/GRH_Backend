package com.example.sirh.auth.service;

import com.example.sirh.auth.entity.User;

import java.util.Set;

public interface ISecurityScopeService {

    User currentUser();

    boolean isAdmin();

    boolean isResponsable();

    boolean isAgent();

    String currentMatricule();

    Long currentAgentId();

    Set<String> allowedMatricules();

    Set<Long> allowedAgentIds();

    void requireOwnershipByMatricule(String matricule);

    void requireOwnershipByAgentId(Long agentId);
}
