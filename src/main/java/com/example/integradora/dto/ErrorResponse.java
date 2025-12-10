package com.example.integradora.dto;

import lombok.Data;

@Data
public class ErrorResponse {
    private String error;
    private String detail;
}