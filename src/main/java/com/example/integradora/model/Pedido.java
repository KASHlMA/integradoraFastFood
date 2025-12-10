package com.example.integradora.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data                 // Genera Getters, Setters, toString, equals, hashCode
@AllArgsConstructor   // Genera el constructor con TODOS los argumentos
@NoArgsConstructor    // Genera el constructor vacío
public class Pedido {

    private int id;
    private String nombreCliente;
    private String descripcion;
    private double monto;
    private String estado;

    // ------------------------------------------------------------------
    // CONSTRUCTOR DE COPIA (MANUAL)
    // Lombok no sabe generar este constructor específico para clonar objetos.
    // Lo necesitamos OBLIGATORIAMENTE para el Historial/Rollback.
    // ------------------------------------------------------------------
    public Pedido(Pedido otro) {
        this.id = otro.id;
        this.nombreCliente = otro.nombreCliente;
        this.descripcion = otro.descripcion;
        this.monto = otro.monto;
        this.estado = otro.estado;
    }
}