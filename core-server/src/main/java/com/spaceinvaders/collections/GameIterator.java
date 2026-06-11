package com.spaceinvaders.collections;
/* La clase GameIterator implementa un iterador para recorrer una lista de elementos dentro de la GameList, utilizando nodos */
public class GameIterator<T> {

    private Node<T> current;

    public GameIterator(GameList<T> list) {
        this.current = list.getHead();
    }

    public boolean hasNext() {
        return current != null;
    }

    public T next() {
        if (current == null) {
            return null;
        }

        T data = current.getData();
        current = current.getNext();

        return data;
    }
}