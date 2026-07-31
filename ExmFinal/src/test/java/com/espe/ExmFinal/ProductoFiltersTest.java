package com.espe.ExmFinal;
import com.espe.ExmFinal.domain.Producto;
import com.espe.ExmFinal.domain.ProductoFilters;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ProductoFiltersTest {

    @Test
    void productoValido_debeRetornarTrue() {

        Producto producto = new Producto(
                1L,
                "Quinua",
                "Quinua",
                new BigDecimal("10"),
                List.of("ventas@exm.com")
        );

        assertTrue(
                ProductoFilters.IS_VALID.test(producto)
        );

    }

    @Test
    void precioCero_debeRetornarFalse() {

        Producto producto = new Producto(
                1L,
                "Quinua",
                "Quinua",
                BigDecimal.ZERO,
                List.of("ventas@exm.com")
        );

        assertFalse(
                ProductoFilters.IS_VALID.test(producto)
        );

    }

    @Test
    void listaVacia_debeRetornarFalse() {

        Producto producto = new Producto(
                1L,
                "Quinua",
                "Quinua",
                new BigDecimal("10"),
                List.of()
        );

        assertFalse(
                ProductoFilters.IS_VALID.test(producto)
        );

    }

}