package com.example.sirh.service.agent;

import com.example.sirh.dto.agent.AgentDocumentCreateUpdateRequest;
import com.example.sirh.dto.agent.AgentDocumentDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AgentDocumentService {

    List<AgentDocumentDto> findByAgentId(Long agentId);

    AgentDocumentDto findById(Long id);

    AgentDocumentDto create(AgentDocumentCreateUpdateRequest request);

    AgentDocumentDto update(Long id, AgentDocumentCreateUpdateRequest request);

    void delete(Long id);

    AgentDocumentDto uploadFile(Long id, MultipartFile file);

    void deleteFile(Long id);
}
