package com.example.sirh.modules.auth.service;

import com.example.sirh.modules.auth.dto.*;
import com.example.sirh.modules.auth.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IAccountManagementService {

    List<AccountDTO> getAllAccounts();

    Page<AccountDTO> searchAccounts(
            String search,
            Role role,
            Boolean enabled,
            Boolean locked,
            Boolean linked,
            Pageable pageable);

    AccountDTO createAccount(AccountCreationRequest request, String performedBy);

    AccountDTO updateRoles(Long userId, RoleUpdateRequest request, String performedBy);

    AccountDTO toggleStatus(Long userId, boolean enabled, String performedBy);

    AccountDTO unlockAccount(Long userId, String performedBy);

    void resetPassword(Long userId, PasswordResetRequest request, String performedBy);

    AccountDTO linkAgent(Long userId, LinkAgentRequest request, String performedBy);
}
