package com.example.sirh.seeder.gestionOrganisationelle;

import com.example.sirh.entity.gestionOrganisationelle.UniteStructurelleEntity;
import com.example.sirh.enums.TypeUniteStructurelle;
import com.example.sirh.repository.gestionOrganisationelle.UniteStructurelleRepository;
import com.example.sirh.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class UniteStructurelleSeeder implements DataSeeder {

    private final UniteStructurelleRepository repository;

    @Override
    public String getComponentName() {
        return "unites-structurelles";
    }

    @Override
    public void seed() {
        UniteStructurelleEntity dirDg = new UniteStructurelleEntity(null, "DIR-DG", "DG", "Direction Generale", TypeUniteStructurelle.DIRECTION, null);
        UniteStructurelleEntity divRh = new UniteStructurelleEntity(null, "DIV-RH", "DRH", "Division Ressources Humaines", TypeUniteStructurelle.DIVISION, dirDg);
        UniteStructurelleEntity srvPa = new UniteStructurelleEntity(null, "SRV-PA", "PAIE", "Service de la Paie", TypeUniteStructurelle.SERVICE, divRh);

        UniteStructurelleEntity dirFin = new UniteStructurelleEntity(null, "DIR-FIN", "DFIN", "Direction Financiere", TypeUniteStructurelle.DIRECTION, null);
        UniteStructurelleEntity divCpt = new UniteStructurelleEntity(null, "DIV-CPT", "COMPTA", "Division de la Comptabilite", TypeUniteStructurelle.DIVISION, dirFin);

        UniteStructurelleEntity dirSi = new UniteStructurelleEntity(null, "DIR-SI", "DSI", "Direction des Systemes d'Info", TypeUniteStructurelle.DIRECTION, null);

        List<UniteStructurelleEntity> unites = List.of(dirDg, divRh, srvPa, dirFin, divCpt, dirSi);
        repository.saveAll(unites);
        System.out.println("Seeded " + unites.size() + " static UniteStructurelles successfully with hierarchical relationships.");
    }

    @Override
    public void clear() {
        repository.deleteAll();
        System.out.println("Cleared UniteStructurelles successfully.");
    }
}
