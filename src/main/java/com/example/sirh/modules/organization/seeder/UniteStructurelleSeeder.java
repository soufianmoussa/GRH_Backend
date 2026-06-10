package com.example.sirh.modules.organization.seeder;

import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import com.example.sirh.modules.organization.enums.TypeUniteStructurelle;
import com.example.sirh.modules.organization.repository.UniteStructurelleRepository;
import com.example.sirh.shared.seeder.DataSeeder;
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
        UniteStructurelleEntity dirDg = new UniteStructurelleEntity(null, "DIR-DG", "DG", "Direction Generale", TypeUniteStructurelle.DIRECTION, null, null);
        UniteStructurelleEntity divRh = new UniteStructurelleEntity(null, "DIV-RH", "DRH", "Division Ressources Humaines", TypeUniteStructurelle.DIVISION, dirDg, null);
        UniteStructurelleEntity srvPa = new UniteStructurelleEntity(null, "SRV-PA", "PAIE", "Service de la Paie", TypeUniteStructurelle.SERVICE, divRh, null);

        UniteStructurelleEntity dirFin = new UniteStructurelleEntity(null, "DIR-FIN", "DFIN", "Direction Financiere", TypeUniteStructurelle.DIRECTION, null, null);
        UniteStructurelleEntity divCpt = new UniteStructurelleEntity(null, "DIV-CPT", "COMPTA", "Division de la Comptabilite", TypeUniteStructurelle.DIVISION, dirFin, null);

        UniteStructurelleEntity dirSi = new UniteStructurelleEntity(null, "DIR-SI", "DSI", "Direction des Systemes d'Info", TypeUniteStructurelle.DIRECTION, null, null);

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
