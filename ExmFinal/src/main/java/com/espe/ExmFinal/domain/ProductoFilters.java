package com.espe.ExmFinal.domain;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;



public class ProductoFilters {


    public static final Predicate<Producto> IS_VALID =
            producto ->
                    producto.getPrecioUsd().doubleValue() > 0
                            &&
                            !producto.getCorreosNotificacion().isEmpty();



    public static final Consumer<Producto> LOG_PRODUCTO =
            producto ->
                    System.out.println(
                            "Procesando producto: "
                                    + producto.getId()
                                    + " - "
                                    + producto.getNombre()
                    );




    public static final Function<Producto, Producto> A_MAYUSCULAS =
            producto ->
                    new Producto(
                            producto.getId(),
                            producto.getNombre().toUpperCase(),
                            producto.getCategoria(),
                            producto.getPrecioUsd(),
                            producto.getCorreosNotificacion()
                    );

}