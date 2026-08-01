package com.espe.ExmFinal.controller;
import com.espe.ExmFinal.domain.Producto;
import com.espe.ExmFinal.service.ProductoService;
import com.espe.ExmFinal.service.PublicidadService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api")
public class AgroSmartController {

    private final ProductoService productoService;
    private final PublicidadService publicidadService;

    public AgroSmartController(
            ProductoService productoService,
            PublicidadService publicidadService
    ) {
        this.productoService = productoService;
        this.publicidadService = publicidadService;
    }

    @GetMapping("/productos")
    public Flux<Producto> obtenerProductos() {
        return productoService.obtenerProductosComercializables();
    }

    @GetMapping("/productos/{id}")
    public Mono<Producto> buscarProducto(
            @PathVariable Long id
    ) {
        return productoService.buscarPorId(id);
    }


    @GetMapping("/agrosmart/publicidad")
    public Mono<String> generarPublicidad(
            @RequestParam String producto,
            @RequestParam String audiencia
    ) {

        return publicidadService.generarPublicidad(
                producto,
                audiencia
        );

    }

}