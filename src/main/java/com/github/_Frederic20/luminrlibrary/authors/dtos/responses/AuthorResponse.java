package com.github._Frederic20.luminrlibrary.authors.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthorResponse {
    private UUID id;
    private String firstName;
    private String lastName;
    private String birthPlace;
    private LocalDate birthDate;
}
