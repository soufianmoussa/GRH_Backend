package com.example.sirh.modules.auth.seeder;

import com.example.sirh.modules.auth.entity.Role;
import com.example.sirh.modules.auth.entity.User;
import com.example.sirh.modules.auth.repository.UserRepository;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.organization.repository.ResponsableUniteRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class UserSeeder implements DataSeeder {

    private final UserRepository userRepository;
    private final AgentRepository agentRepository;
    private final AffectationAgentPosteRepository affectationAgentPosteRepository;
    private final ResponsableUniteRepository responsableUniteRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public String getComponentName() {
        return "users";
    }

    @Override
    public void seed() {
        List<Agent> agents = agentRepository.findAll();
        if (agents.isEmpty()) {
            System.err.println("Required dependency (Agent) is missing. Please seed agents first.");
            return;
        }

        String commonPassword = passwordEncoder.encode("password123");
        List<User> usersToSave = new ArrayList<>();

        for (Agent agent : agents) {
            Set<Role> roles = new HashSet<>();
            
            // Check if agent has an active affectation
            boolean hasAffectation = affectationAgentPosteRepository.findByAgentIdOrderByDateDebutDesc(agent.getId()).stream()
                    .anyMatch(a -> a.getStatut() == com.example.sirh.modules.organization.enums.StatutAffectation.ACTIVE);
            
            if (hasAffectation) {
                roles.add(Role.AGENT);
            }
            
            // Check if agent is assigned as a Responsable
            boolean isResponsable = responsableUniteRepository.findAll().stream()
                    .anyMatch(r -> r.getAgent().getId().equals(agent.getId()));
            
            if (isResponsable) {
                roles.add(Role.RESPONSABLE_UNITE);
            }
            
            // Only create an account if they actually have a role
            if (!roles.isEmpty()) {
                // Generate username like "prenom.nom" e.g., "omar.idrissi"
                String username = (agent.getPrenom() + "." + agent.getNom()).toLowerCase().replaceAll("\\s+", "");
                usersToSave.add(User.builder()
                        .username(username)
                        .password(commonPassword)
                        .roles(roles)
                        .matricule(agent.getMatricule())
                        .agent(agent)
                        .enabled(true)
                        .build());
            }
        }

        userRepository.saveAll(usersToSave);
        System.out.println("Seeded " + usersToSave.size() + " User accounts successfully based on active affectations and responsabilités.");
    }

    @Override
    public void clear() {
        safeClear(userRepository);
    }
}
