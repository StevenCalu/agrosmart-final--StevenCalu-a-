package com.espe.ExmFinal.config;
import com.espe.ExmFinal.entity.ProductoEntity;
import com.espe.ExmFinal.repository.ProductoRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;


@Component
public class DataInitializer implements CommandLineRunner {


    private final ProductoRepository repository;


    public DataInitializer(ProductoRepository repository) {
        this.repository = repository;
    }


    @Override
    public void run(String... args) {


        if(repository.count() == 0) {


            repository.save(new ProductoEntity(
                    "Quinua Blanca",
                    new BigDecimal("12.50"),
                    500,
                    "Quinua",
                    "ventas@exm.com"
            ));


            repository.save(new ProductoEntity(
                    "Quinua Roja ",
                    new BigDecimal("15.75"),
                    300,
                    "Quinua",
                    "cliente@exm.com"
            ));


            repository.save(new ProductoEntity(
                    "Quinua Negra",
                    new BigDecimal("18.90"),
                    250,
                    "Quinua",
                    "info@exm.com"
            ));


            repository.save(new ProductoEntity(
                    "Quinua Sin Precio",
                    BigDecimal.ZERO,
                    100,
                    "Quinua",
                    "ventas@exm.com"
            ));



            repository.save(new ProductoEntity(
                    "Quinua Sin Correos",
                    new BigDecimal("10.00"),
                    150,
                    "Quinua",
                    ""
            ));
        }
    }
}