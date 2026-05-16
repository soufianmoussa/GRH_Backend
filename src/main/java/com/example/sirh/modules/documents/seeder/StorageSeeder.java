package com.example.sirh.modules.documents.seeder;

import com.example.sirh.modules.leave.entity.DemandeCongeEntity;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.modules.leave.repository.DemandeCongeRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.shared.seeder.DataSeeder;
import com.example.sirh.modules.documents.service.LeaveDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
@RequiredArgsConstructor
public class StorageSeeder implements DataSeeder {

    private final LeaveDocumentService leaveDocumentService;
    private final DemandeCongeRepository demandeCongeRepository;
    private final StoredFileRepository storedFileRepository;

    @Override
    public String getComponentName() {
        return "storage";
    }

    @Override
    public void seed() {
        List<DemandeCongeEntity> demandes = demandeCongeRepository.findAll();
        if (demandes.isEmpty()) {
            System.err.println("No DemandeConge found. Cannot seed storage document.");
            return;
        }

        DemandeCongeEntity targetDemande = demandes.get(0);

        File file = new File("E:\\M3\\Stage\\Internship-Project\\Project-needs\\test_pdf.pdf");
        if (!file.exists()) {
            System.err.println("File not found at: " + file.getAbsolutePath());
            return;
        }

        MultipartFile multipartFile = new CustomMultipartFile(file);

        try {
            leaveDocumentService.upload(targetDemande.getId(), FileCategory.MEDICAL_CERTIFICATE, multipartFile);
            System.out.println("Seeded 1 StoredFile (MEDICAL_CERTIFICATE) for DemandeConge ID: " + targetDemande.getId());
        } catch (Exception e) {
            System.err.println("Failed to seed storage: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void clear() {
        safeClear(storedFileRepository);
    }

    private static class CustomMultipartFile implements MultipartFile {
        private final File file;

        public CustomMultipartFile(File file) {
            this.file = file;
        }

        @Override
        public String getName() {
            return "file";
        }

        @Override
        public String getOriginalFilename() {
            return file.getName();
        }

        @Override
        public String getContentType() {
            return "application/pdf";
        }

        @Override
        public boolean isEmpty() {
            return file.length() == 0;
        }

        @Override
        public long getSize() {
            return file.length();
        }

        @Override
        public byte[] getBytes() throws IOException {
            try (FileInputStream fis = new FileInputStream(file)) {
                return fis.readAllBytes();
            }
        }

        @Override
        public InputStream getInputStream() throws IOException {
            return new FileInputStream(file);
        }

        @Override
        public void transferTo(File dest) throws IOException, IllegalStateException {
            // Not needed for Minio upload
        }
    }
}
