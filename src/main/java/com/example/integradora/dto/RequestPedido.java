package com.example.integradora.dto;

import lombok.Data;

@Data
public class RequestPedido {
    private String nombreCliente;
    private String descripcion;
    private double monto;
}