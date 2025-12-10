package com.example.integradora.datastructures;

import com.example.integradora.model.Pedido;

public class SinglyLinkedList {

    private Node<Pedido> head;
    private int size;

    public void add(Pedido p) {
        Node<Pedido> newNode = new Node<>(p);

        if (head == null) {
            head = newNode;
        } else {
            Node<Pedido> current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = newNode;
        }
        size++;
    }

    public Pedido findById(int id) {
        Node<Pedido> current = head;
        while (current != null) {
            if (current.data.getId() == id) return current.data;
            current = current.next;
        }
        return null;
    }

    public boolean removeById(int id) {
        if (head == null) return false;

        if (head.data.getId() == id) {
            head = head.next;
            size--;
            return true;
        }

        Node<Pedido> current = head;
        while (current.next != null) {
            if (current.next.data.getId() == id) {
                current.next = current.next.next;
                size--;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public double calcularTotalRecursivo() {
        return calculateRecursiveInternal(head);
    }

    private double calculateRecursiveInternal(Node<Pedido> node) {
        if (node == null) return 0;
        return node.data.getMonto() + calculateRecursiveInternal(node.next);
    }

    public Pedido[] toArray() {
        Pedido[] array = new Pedido[size];
        Node<Pedido> current = head;
        int i = 0;
        while (current != null) {
            array[i] = current.data;
            current = current.next;
            i++;
        }
        return array;
    }

    public int size() { return size; }
}