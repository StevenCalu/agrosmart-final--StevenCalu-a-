package com.espe.ExmFinal.service;

import com.espe.ExmFinal.domain.Producto;
import com.espe.ExmFinal.domain.ProductoFilters;
import com.espe.ExmFinal.exeption.ProductoNoEncontradoException;
import com.espe.ExmFinal.mapper.ProductoMapper;
import com.espe.ExmFinal.repository.ProductoRepository;

import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;
import java.util.List;


@Service
public class ProductoService {


    private final ProductoRepository repository;

    private static final Producto PRODUCTO_GENERICO =
            new Producto(
                    0L,
                    "Producto no disponible",
                    "Quinua",
                    BigDecimal.ZERO,
                    List.of()
            );


    public ProductoService(
            ProductoRepository repository
    ){
        this.repository = repository;
    }



    public Flux<Producto> obtenerProductosComercializables(){


        return Mono.fromCallable(
                        repository::findAll
                )

                //fromCallable se utiliza porque repository.findAll() de JPA es una operación bloqueante//

                .subscribeOn(
                        Schedulers.boundedElastic()
                )

                /*
                 * subscribeOn se utilizo porque cambia el hilo donde se ejecuta la operación bloqueante
                 * boundedElastic puede tener acceso a BD asi evita el bloqueo del hilo de WebFlux
                 */


                .flatMapMany(
                        Flux::fromIterable
                )

                //flatMapMany convierte el Mono<List<ProductoEntity>> que se obtuvo de la Base de Datos en un Flux<ProductoEntity> lo que nos permite procesar cada producto//


                .map(
                        ProductoMapper::toDominio
                )

                //  se utilizo map para que transforme cada entidad JPA en un objeto del dominio Producto//


                .map(
                        ProductoFilters.A_MAYUSCULAS
                )

                // se utilizo map ya que este convierte los datos a mayusculas//


                .filter(
                        ProductoFilters.IS_VALID
                )

                //Se utilizo filter para descartar los productos que no cumplen la regla propuesta//


                .doOnNext(
                        ProductoFilters.LOG_PRODUCTO
                )

                //Se utilizo doOnNext para registrar la informacion//



                .defaultIfEmpty(
                        PRODUCTO_GENERICO
                );

        // se utilizo defaultIfEmpty para poder generar un producto generico cuando ningun producto pasa el filtro//
    }




    public Mono<Producto> buscarPorId(Long id){


        return Mono.fromCallable(

                        () -> repository.findById(id)

                )

                // se utilizo fromCallable porque repository.findById() de JPA es una operación bloqueante//


                .subscribeOn(
                        Schedulers.boundedElastic()
                )

                //Se utiliza subscribeOn para ejcutar la consulta de base de datos en un hilo para operaciones bloqueantes y no bloquea WebFlux//

                .flatMap(
                        optional ->
                                Mono.justOrEmpty(optional)
                )

                // se utilizo flatMap para convertir el Optional retornado por JPA en un Mono//


                .map(
                        ProductoMapper::toDominio
                )

                // se utilizo map para convertir la entidad de persistencia ProductoEntity//

                .switchIfEmpty(

                        Mono.error(
                                new ProductoNoEncontradoException(id)
                        )

                );

        //se utilizo switchIfEmpty para devolver un error controlado cuando no se encuentra ningun producto//

    }

}