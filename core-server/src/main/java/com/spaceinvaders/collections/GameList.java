package com.spaceinvaders.collections;

import java.util.function.Predicate;

/* La clase GameList es una lista enlazada de elementos de tipo T que sirve para almacenar objetos del juevo. Permite agregar elementos, buscarlos, eliminarlos, recorrerlos, consultar su cantidad y vaciar la lista */

public class GameList<T> {

    private Node<T> head;
    private int size;

    public GameList() {
        this.head = null;
        this.size = 0;
    }

    public void add(T data) {
        Node<T> newNode = new Node<>(data);

        if (head == null) {
            head = newNode;
            size++;
            return;
        }

        Node<T> current = head;

        while (current.getNext() != null) {
            current = current.getNext();
        }

        current.setNext(newNode);
        size++;
    }

    public void addFirst(T data) {
        Node<T> newNode = new Node<>(data);

        newNode.setNext(head);
        head = newNode;

        size++;
    }

    public T get(int index) {
        validateIndex(index);

        Node<T> current = head;
        int counter = 0;

        while (counter < index) {
            current = current.getNext();
            counter++;
        }

        return current.getData();
    }

    public T find(Predicate<T> predicate) {
        Node<T> current = head;

        while (current != null) {
            if (predicate.test(current.getData())) {
                return current.getData();
            }

            current = current.getNext();
        }

        return null;
    }

    public boolean remove(Predicate<T> predicate) {
        if (head == null) {
            return false;
        }

        if (predicate.test(head.getData())) {
            head = head.getNext();
            size--;
            return true;
        }

        Node<T> previous = head;
        Node<T> current = head.getNext();

        while (current != null) {
            if (predicate.test(current.getData())) {
                previous.setNext(current.getNext());
                size--;
                return true;
            }

            previous = current;
            current = current.getNext();
        }

        return false;
    }

    public void forEach(GameListAction<T> action) {
        Node<T> current = head;

        while (current != null) {
            action.execute(current.getData());
            current = current.getNext();
        }
    }

    public boolean contains(Predicate<T> predicate) {
        return find(predicate) != null;
    }

    public void clear() {
        head = null;
        size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public Node<T> getHead() {
        return head;
    }

    private void validateIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Indice fuera de rango: " + index);
        }
    }
}