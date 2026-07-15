package com.duoc.cursos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class InscripcionRequest {
    @NotBlank
    private String nombreEstudiante;

    @NotBlank
    @Email
    private String emailEstudiante;

    @NotEmpty
    private List<Long> cursoIds;
}
