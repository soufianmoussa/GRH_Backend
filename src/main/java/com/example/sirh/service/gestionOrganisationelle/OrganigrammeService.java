package com.example.sirh.service.gestionOrganisationelle;

import com.example.sirh.dto.gestionOrganisationelle.OrganigrammeNodeDto;

import java.util.List;

public interface OrganigrammeService {

    /**
     * Builds the full organisational tree (Direction → Division → Service)
     * with current responsables, postes, and active occupants per poste.
     */
    List<OrganigrammeNodeDto> getOrganigramme();
}
