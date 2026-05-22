package com.spaceinvaders.collections;

@FunctionalInterface
public interface GameListAction<T> {

    void execute(T item);
}