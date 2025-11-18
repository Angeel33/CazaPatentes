package com.example.cazapatentes.utilidades;

public interface CallbackRepositorio<T> {
    void onExito(T resultado);
    void onError(Exception excepcion);
}