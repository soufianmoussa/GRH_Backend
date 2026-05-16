package com.example.sirh.service.agent;

import com.example.sirh.dto.agent.AdresseDto;
import com.example.sirh.dto.agent.CoordonneesProfessionnellesDto;

import java.util.List;

public interface AgentSelfEditService {

    List<AdresseDto> updateMyAdresses(List<AdresseDto> dtos);

    CoordonneesProfessionnellesDto updateMyCoordonneesPro(CoordonneesProfessionnellesDto dto);
}
