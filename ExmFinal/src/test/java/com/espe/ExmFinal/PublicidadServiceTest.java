package com.espe.ExmFinal;
import com.espe.ExmFinal.service.AgroSmartAIService;
import com.espe.ExmFinal.service.PublicidadService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;

class PublicidadServiceTest {

    @Test
    void generarPublicidad_cuandoElModeloResponde_debeEmitirLaPublicidad() {

        // Arrange
        AgroSmartAIService ia = Mockito.mock(AgroSmartAIService.class);

        Mockito.when(ia.generarPublicidad(any(), any()))
                .thenReturn("La mejor quinua orgánica para una alimentación saludable.");

        PublicidadService service = new PublicidadService(ia);

        // Act & Assert
        StepVerifier.create(
                        service.generarPublicidad(
                                "Quinua",
                                "tiendas de alimentación saludable"
                        )
                )
                .expectNext("La mejor quinua orgánica para una alimentación saludable.")
                .verifyComplete();
    }

    @Test
    void generarPublicidad_cuandoElProveedorFalla_debeEmitirMensajeDeRespaldo() {

        // Arrange
        AgroSmartAIService ia = Mockito.mock(AgroSmartAIService.class);

        Mockito.when(ia.generarPublicidad(any(), any()))
                .thenThrow(new RuntimeException("429 Too Many Requests"));

        PublicidadService service = new PublicidadService(ia);

        // Act & Assert
        StepVerifier.create(
                        service.generarPublicidad(
                                "Quinua",
                                "tiendas de alimentación saludable"
                        )
                )
                .expectNextMatches(texto ->
                        texto.contains("Publicidad no disponible"))
                .verifyComplete();
    }

}