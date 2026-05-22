package com.spaceinvaders.collections;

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