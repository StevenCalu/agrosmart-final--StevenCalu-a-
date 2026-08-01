package com.espe.ExmFinal;
import com.espe.ExmFinal.domain.Producto;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductoTest {

    @Test
    void getCorreosNotificacion_alMutarListaOriginal_noDebeModificarProducto() {

        // Arrange
        List<String> correos = new ArrayList<>();
        correos.add("ventas@exm.com");

        Producto producto = new Producto(
                1L,
                "Quinua",
                "Quinua",
                new BigDecimal("10.50"),
                correos
        );

        // Act
        correos.add("otro@mail.com");

        // Assert
        assertEquals(1, producto.getCorreosNotificacion().size());
        assertNotSame(correos, producto.getCorreosNotificacion());
    }

    @Test
    void getCorreosNotificacion_listaDebeSerInmodificable() {

        // Arrange
        Producto producto = new Producto(
                1L,
                "Quinua",
                "Quinua",
                new BigDecimal("10"),
                List.of("ventas@exm.com")
        );

        // Act & Assert
        assertThrows(
                UnsupportedOperationException.class,
                () -> producto.getCorreosNotificacion().add("nuevo@mail.com")
        );
    }

}