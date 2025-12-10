package com.example.integradora.service;

import com.example.integradora.dto.RequestPedido;
import com.example.integradora.model.Historial;
import com.example.integradora.model.Pedido;
import com.example.integradora.datastructures.SinglyLinkedList;
import com.example.integradora.datastructures.QueuePedidos;
import com.example.integradora.datastructures.StackHistorial;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class PedidoService {
    private final SinglyLinkedList listaPedidos = new SinglyLinkedList();
    private final QueuePedidos colaDespacho = new QueuePedidos();
    private final StackHistorial pilaHistorial = new StackHistorial();

    private int contadorId = 1;


    public Pedido registrarPedido(RequestPedido peticion) {
        Pedido pedidoNuevo = new Pedido(
                contadorId++,
                peticion.getNombreCliente(),
                peticion.getDescripcion(),
                peticion.getMonto(),
                "REGISTRADO"
        );

        listaPedidos.add(pedidoNuevo);

        colaDespacho.enqueue(pedidoNuevo);


        pilaHistorial.push(new Historial("CREAR", new Pedido(pedidoNuevo)));

        return pedidoNuevo;
    }


    public Pedido[] listarPedidos() {
        return listaPedidos.toArray();
    }


    public Pedido buscarPedido(int idBuscado) {
        return listaPedidos.findById(idBuscado);
    }

    public Pedido cancelarPedido(int idParaCancelar) {
        Pedido pedidoEncontrado = listaPedidos.findById(idParaCancelar);

        if (pedidoEncontrado != null) {
            pilaHistorial.push(new Historial("CANCELAR", new Pedido(pedidoEncontrado)));

            pedidoEncontrado.setEstado("CANCELADO");

            colaDespacho.removeById(idParaCancelar);
        }
        return pedidoEncontrado;
    }


    public Pedido despacharPedido() {
        if (colaDespacho.isEmpty())
            return null;

        Pedido pedidoDeLaCola = colaDespacho.dequeue();

        Pedido pedidoEnLista = listaPedidos.findById(pedidoDeLaCola.getId());

        if (pedidoEnLista != null) {
            pilaHistorial.push(new Historial("DESPACHAR", new Pedido(pedidoEnLista)));
            pedidoEnLista.setEstado("DESPACHADO");
            return pedidoEnLista;
        }
        return pedidoDeLaCola;
    }

    public Map<String, Object> obtenerEstadisticas() {
        Map<String, Object> estadisticas = new HashMap<>();

        Pedido[] todosLosPedidos = listaPedidos.toArray();

        estadisticas.put("totalPedidos", todosLosPedidos.length);

        int totalRegistrados = 0;
        int totalDespachados = 0;
        int totalCancelados = 0;

        for (Pedido pedidoActual : todosLosPedidos) {
            if (pedidoActual.getEstado().equals("REGISTRADO")) totalRegistrados++;
            else if (pedidoActual.getEstado().equals("DESPACHADO")) totalDespachados++;
            else if (pedidoActual.getEstado().equals("CANCELADO")) totalCancelados++;
        }

        estadisticas.put("totalRegistrados", totalRegistrados);
        estadisticas.put("totalDespachados", totalDespachados);
        estadisticas.put("totalCancelados", totalCancelados);
        estadisticas.put("colaPendientes", colaDespacho.toArray().length);
        estadisticas.put("totalMonto", listaPedidos.calcularTotalRecursivo());

        return estadisticas;
    }


    public double calcularTotalRecursivo() {
        return listaPedidos.calcularTotalRecursivo();
    }

    public String rollback() {
        if (pilaHistorial.isEmpty()) return null;

        Historial historialRecuperado = pilaHistorial.pop();

        String tipoOperacion = historialRecuperado.getTipoOperacion();
        Pedido copiaSnapshot = historialRecuperado.getPedidoSnapshot();

        if (tipoOperacion.equals("CREAR")) {
            listaPedidos.removeById(copiaSnapshot.getId());  // Borrar de la lista
            colaDespacho.removeById(copiaSnapshot.getId());  // Borrar de la cola
            return "Rollback CREAR: Pedido " + copiaSnapshot.getId() + " eliminado.";
        }
        else if (tipoOperacion.equals("CANCELAR") || tipoOperacion.equals("DESPACHAR")) {

            Pedido pedidoActual = listaPedidos.findById(copiaSnapshot.getId());

            if (pedidoActual != null) {
                pedidoActual.setEstado(copiaSnapshot.getEstado());

                if (copiaSnapshot.getEstado().equals("REGISTRADO")) {
                    colaDespacho.enqueue(pedidoActual);
                }
            }
            return "Rollback " + tipoOperacion + ": Pedido " + copiaSnapshot.getId() + " restaurado a " + copiaSnapshot.getEstado();
        }

        return "Operación desconocida";
    }
}