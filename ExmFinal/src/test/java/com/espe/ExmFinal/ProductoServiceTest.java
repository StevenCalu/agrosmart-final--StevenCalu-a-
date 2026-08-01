package com.espe.ExmFinal;
import com.espe.ExmFinal.domain.Producto;
import com.espe.ExmFinal.entity.ProductoEntity;
import com.espe.ExmFinal.exeption.ProductoNoEncontradoException;
import com.espe.ExmFinal.repository.ProductoRepository;

import com.espe.ExmFinal.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

class ProductoServiceTest {

    @Test
    void obtenerProductosComercializables_conTresValidosYDosInvalidos_debeEmitirSoloLosValidos() {

        // Arrange
        ProductoRepository repo = Mockito.mock(ProductoRepository.class);

        Mockito.when(repo.findAll())
                .thenReturn(datosDePrueba());

        ProductoService service = new ProductoService(repo);

        // Act
        Flux<Producto> flujo = service.obtenerProductosComercializables();

        // Assert
        StepVerifier.create(flujo)
                .expectNextCount(3)
                .verifyComplete();
    }

    @Test
    void obtenerProductosComercializables_cuandoTodosSonInvalidos_debeEmitirProductoGenerico() {

        // Arrange
        ProductoRepository repo = Mockito.mock(ProductoRepository.class);

        Mockito.when(repo.findAll())
                .thenReturn(datosInvalidos());

        ProductoService service = new ProductoService(repo);

        // Act
        Flux<Producto> flujo = service.obtenerProductosComercializables();

        // Assert
        StepVerifier.create(flujo)
                .expectNextMatches(producto ->
                        producto.getNombre().equals("Producto no disponible"))
                .verifyComplete();
    }

    @Test
    void buscarPorId_cuandoNoExiste_debeLanzarProductoNoEncontradoException() {

        // Arrange
        ProductoRepository repo = Mockito.mock(ProductoRepository.class);

        Mockito.when(repo.findById(99L))
                .thenReturn(Optional.empty());

        ProductoService service = new ProductoService(repo);

        // Act
        Mono<Producto> resultado = service.buscarPorId(99L);

        // Assert
        StepVerifier.create(resultado)
                .expectError(ProductoNoEncontradoException.class)
                .verify();
    }

    private List<ProductoEntity> datosDePrueba() {

        return List.of(

                new ProductoEntity(
                        "Quinua Blanca",
                        new BigDecimal("12.50"),
                        500,
                        "Quinua",
                        "ventas@exm.com"
                ),

                new ProductoEntity(
                        "Quinua Roja",
                        new BigDecimal("15.75"),
                        300,
                        "Quinua",
                        "cliente@exm.com"
                ),

                new ProductoEntity(
                        "Quinua Negra",
                        new BigDecimal("18.90"),
                        250,
                        "Quinua",
                        "info@exm.com"
                ),

                new ProductoEntity(
                        "Quinua Sin Precio",
                        BigDecimal.ZERO,
                        100,
                        "Quinua",
                        "ventas@exm.com"
                ),

                new ProductoEntity(
                        "Quinua Sin Correos",
                        new BigDecimal("10.00"),
                        150,
                        "Quinua",
                        ""
                )
        );
    }

    private List<ProductoEntity> datosInvalidos() {

        return List.of(

                new ProductoEntity(
                        "Producto 1",
                        BigDecimal.ZERO,
                        100,
                        "Quinua",
                        "ventas@exm.com"
                ),

                new ProductoEntity(
                        "Producto 2",
                        new BigDecimal("10.00"),
                        150,
                        "Quinua",
                        ""
                )
        );
    }

}