package com.espe.ExmFinal.mapper;
import com.espe.ExmFinal.domain.Producto;
import com.espe.ExmFinal.entity.ProductoEntity;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;



public class ProductoMapper {


    public static Producto toDominio(
            ProductoEntity entity
    ){


        List<String> correos;


        if(entity.getCorreosNotificacion() == null ||
                entity.getCorreosNotificacion().isBlank()){


            correos = Collections.emptyList();

        }else{


            correos =
                    Arrays.stream(
                                    entity.getCorreosNotificacion()
                                            .split(",")
                            )
                            .map(String::trim)
                            .toList();

        }



        return new Producto(

                entity.getIdProducto(),

                entity.getNombreProducto(),

                entity.getCategoria(),

                entity.getPrecioUsd(),

                correos

        );
    }

}