package com.example.sirh.modules.leave.dto;

import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class JourFerieDto {
    private Long id;
    private LocalDate date;
    private String label;
    private String type;
    private Boolean recurring;
    private String countryCode;
}
