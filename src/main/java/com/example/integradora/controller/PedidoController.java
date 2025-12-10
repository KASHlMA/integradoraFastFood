package com.example.integradora.controller;

import com.example.integradora.dto.ErrorResponse;
import com.example.integradora.dto.RequestPedido;
import com.example.integradora.model.Pedido;
import com.example.integradora.service.PedidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {
    @Autowired
    PedidoService service;

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody RequestPedido request) {

        try {
            if(request == null ||
                    request.getNombreCliente() == null || request.getNombreCliente().isBlank() ||
                    request.getDescripcion() == null || request.getDescripcion().isBlank() ||
                    request.getMonto() <= 0) {

                ErrorResponse error = new ErrorResponse();
                error.setError("Peticion incorrecta");
                error.setDetail("Datos invalidos: Faltan campos o el monto es negativo");
                //400 (Bad Request)
                return ResponseEntity.badRequest().body(error);
            }

            //Guarda en la Lista y Cola
            Pedido nuevo = service.registrarPedido(request);
            //codigo 200 (OK) el pedido se creo
            return ResponseEntity.ok(nuevo);

        } catch(RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("ERROR " + e.getMessage());
        } catch(Exception e) {
            //codigo 500 (Internal Server Error)
            ErrorResponse error = new ErrorResponse();
            error.setError("Error general");
            error.setDetail(e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @GetMapping
    public ResponseEntity<?> listar() {
        try {
            // Llama al servicio para obtener el arreglo de pedidos de la Lista Enlazada
            return ResponseEntity.ok(service.listarPedidos());
        } catch(Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setError("Error general");
            error.setDetail(e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> buscar(@PathVariable int id) {
        // @PathVariable toma el número de la URL (ej: /api/pedidos/5) y lo mete en la variable 'id'
        try {
            Pedido pedido = service.buscarPedido(id);

            if(pedido == null) {
                ErrorResponse error = new ErrorResponse();
                error.setError("No encontrado");
                error.setDetail("No existe pedido con ID: " + id);
                //404 (Not Found)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            return ResponseEntity.ok(pedido);

        } catch(Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setError("Error general");
            error.setDetail(e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelar(@PathVariable int id) {

        try {
            // Intenta cancelar el pedido en el servicio (y sacarlo de la cola)
            Pedido pedido = service.cancelarPedido(id);

            if(pedido == null) {
                ErrorResponse error = new ErrorResponse();
                error.setError("No encontrado");
                error.setDetail("No existe pedido para cancelar con ID: " + id);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
            }

            return ResponseEntity.ok(pedido);

        } catch(Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setError("Error general");
            error.setDetail(e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @PostMapping("/despachar")
    public ResponseEntity<?> despachar() {

        try {
            // Llama al servicio para atender al primero de la Queue (FIFO)
            Pedido pedido = service.despacharPedido();

            if(pedido == null) {
                ErrorResponse error = new ErrorResponse();
                error.setError("Cola vacia");
                error.setDetail("No hay pedidos pendientes por despachar");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }

            return ResponseEntity.ok(pedido);

        } catch(Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setError("Error general");
            error.setDetail(e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }

    @GetMapping("/estadisticas")
    public ResponseEntity<?> estadisticas() {
        try {
            // Devuelve un Mapa con los conteos (registrados, despachados, etc.)
            return ResponseEntity.ok(service.obtenerEstadisticas());
        } catch(Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setError("Error general");
            error.setDetail(e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }


    @GetMapping("/total-recursivo")
    public ResponseEntity<?> totalRecursivo() {
        try {
            double total = service.calcularTotalRecursivo();
            return ResponseEntity.ok("{\"total\":" + total + "}");
        } catch(Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setError("Error general");
            error.setDetail(e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }


    @PostMapping("/rollback")
    public ResponseEntity<?> rollback() {
        try {
            Object rollback = service.rollback();

            if(rollback == null) {
                ErrorResponse error = new ErrorResponse();
                error.setError("Sin historial");
                error.setDetail("No hay operaciones para revertir");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
            }
            return ResponseEntity.ok(rollback);

        } catch(Exception e) {
            ErrorResponse error = new ErrorResponse();
            error.setError("Error general");
            error.setDetail(e.getMessage());
            return ResponseEntity.internalServerError().body(error);
        }
    }
}