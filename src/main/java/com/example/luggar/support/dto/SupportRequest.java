package com.example.luggar.support.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SupportRequest(@NotBlank @Size(max = 1000) String message){}
