package com.espe.ExmFinal.exeption;



public class ProductoNoEncontradoException extends RuntimeException {


    public ProductoNoEncontradoException(Long id) {

        super("Producto no encontrado con id: " + id);

    }

}