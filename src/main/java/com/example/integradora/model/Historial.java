package com.example.integradora.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Historial {
    private String tipoOperacion;
    private Pedido pedidoSnapshot;
}