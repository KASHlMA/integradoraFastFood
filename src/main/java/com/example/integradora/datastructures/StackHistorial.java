package com.example.integradora.datastructures;

import com.example.integradora.model.Historial;

public class StackHistorial {

    private Node<Historial> top;
    private int size;

    public void push(Historial h) {
        Node<Historial> newNode = new Node<>(h);
        newNode.next = top;
        top = newNode;
        size++;
    }

    public Historial pop() {
        if (top == null) return null;
        Historial h = top.data;
        top = top.next;
        size--;
        return h;
    }

    public boolean isEmpty() { return top == null; }
}