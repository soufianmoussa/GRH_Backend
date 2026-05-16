package com.example.sirh.modules.agent.service;

import com.example.sirh.modules.agent.dto.AdresseDto;
import com.example.sirh.modules.agent.dto.CoordonneesProfessionnellesDto;

import java.util.List;

public interface AgentSelfEditService {

    List<AdresseDto> updateMyAdresses(List<AdresseDto> dtos);

    CoordonneesProfessionnellesDto updateMyCoordonneesPro(CoordonneesProfessionnellesDto dto);
}
