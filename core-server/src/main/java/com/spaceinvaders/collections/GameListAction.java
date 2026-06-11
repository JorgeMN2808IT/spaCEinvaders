package com.spaceinvaders.collections;
/* Funcionalidad para ejecutar una acción sobre cada elemento de la lista */
@FunctionalInterface
public interface GameListAction<T> {

    void execute(T item);
}