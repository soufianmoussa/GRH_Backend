package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.dto.OrganigrammeNodeDto;

import java.util.List;

public interface OrganigrammeService {

    /**
     * Builds the full organisational tree (Direction → Division → Service)
     * with current responsables, postes, and active occupants per poste.
     */
    List<OrganigrammeNodeDto> getOrganigramme();
}
