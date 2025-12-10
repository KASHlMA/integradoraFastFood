package com.example.integradora.datastructures;

import com.example.integradora.model.Pedido;

public class QueuePedidos {

    private Node<Pedido> front;
    private Node<Pedido> rear;

    public void enqueue(Pedido p) {
        Node<Pedido> newNode = new Node<>(p);
        if (rear == null) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
    }

    public Pedido dequeue() {
        if (front == null) return null;

        Pedido p = front.data;
        front = front.next;

        if (front == null) rear = null;
        return p;
    }

    public boolean isEmpty() { return front == null; }

    public Pedido[] toArray() {
        int count = 0;
        Node<Pedido> temp = front;
        while (temp != null) {
            count++;
            temp = temp.next;
        }

        Pedido[] array = new Pedido[count];
        temp = front;
        int i = 0;
        while (temp != null) {
            array[i] = temp.data;
            temp = temp.next;
            i++;
        }
        return array;
    }

    public void removeById(int id) {
        if (front == null) return;

        if (front.data.getId() == id) {
            front = front.next;
            if (front == null) rear = null;
            return;
        }

        Node<Pedido> previous = front;
        Node<Pedido> current = front.next;

        while (current != null) {
            if (current.data.getId() == id) {
                previous.next = current.next;
                if (current == rear) {
                    rear = previous;
                }
                return;
            }
            previous = current;
            current = current.next;
        }
    }
}