package com.example.sirh.modules.leave.seeder;

import com.example.sirh.modules.leave.entity.TypeCongeEntity;
import com.example.sirh.modules.leave.repository.TypeCongeRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TypeCongeSeeder implements DataSeeder {

    private final TypeCongeRepository repository;

    @Override
    public String getComponentName() {
        return "types-conge";
    }

    @Override
    public void seed() {
        if (repository.count() > 0) {
            System.out.println("TypesConge already seeded.");
            return;
        }

        List<TypeCongeEntity> types = List.of(
                TypeCongeEntity.builder().code("ANNUEL").label("Congé annuel").deductible(true).requiresAttachment(false).requiresMedicalCertificate(false).minAdvanceNoticeDays(3).active(true).countsWorkingDaysOnly(true).requiresApproval(true).defaultBaseDays(22).build(),
                TypeCongeEntity.builder().code("MALADIE").label("Congé de maladie").deductible(false).requiresAttachment(true).requiresMedicalCertificate(true).maxDurationDays(90).active(true).countsWorkingDaysOnly(true).requiresApproval(true).defaultBaseDays(90).build(),
                TypeCongeEntity.builder().code("MATERNITE").label("Congé de maternité").deductible(false).requiresAttachment(true).requiresMedicalCertificate(true).maxDurationDays(98).active(true).countsWorkingDaysOnly(false).requiresApproval(true).defaultBaseDays(98).build(),
                TypeCongeEntity.builder().code("PATERNITE").label("Congé de paternité").deductible(false).requiresAttachment(false).requiresMedicalCertificate(false).maxDurationDays(15).active(true).countsWorkingDaysOnly(false).requiresApproval(true).defaultBaseDays(3).build(),
                TypeCongeEntity.builder().code("SANS_SOLDE").label("Congé sans solde").deductible(false).requiresAttachment(false).requiresMedicalCertificate(false).minAdvanceNoticeDays(5).active(true).countsWorkingDaysOnly(true).requiresApproval(true).defaultBaseDays(0).build(),
                TypeCongeEntity.builder().code("EXCEPTIONNEL").label("Congé exceptionnel").deductible(false).requiresAttachment(true).requiresMedicalCertificate(false).maxDurationDays(10).active(true).countsWorkingDaysOnly(true).requiresApproval(true).defaultBaseDays(10).build(),
                TypeCongeEntity.builder().code("COMPENSATOIRE").label("Congé compensatoire").deductible(true).requiresAttachment(false).requiresMedicalCertificate(false).active(true).countsWorkingDaysOnly(true).requiresApproval(true).defaultBaseDays(0).build()
        );

        repository.saveAll(types);
        System.out.println("Seeded " + types.size() + " TypesConge successfully.");
    }

    @Override
    public void clear() {
        safeClear(repository);
    }
}
