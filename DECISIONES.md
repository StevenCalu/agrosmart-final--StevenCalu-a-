# 🧭 DECISIONES.md 
— Bitácora de diseño

> **Instrucciones.** Completa **una entrada por fase**, en **primera persona** y
> **refiriéndote a tu propio código**: nombres reales de tus clases, tu tabla, tus
> líneas, tu salida real de terminal.
>
> ❌ **No puntúa** una justificación genérica que podría pegarse en cualquier proyecto
> (ej.: *"usé boundedElastic porque es una buena práctica para operaciones bloqueantes"*).
> ✅ **Sí puntúa** una justificación anclada a tu código (ej.: *"en `ProductoService`
> línea 34 envolví `productoRepository.findAll()` porque Hibernate abre la conexión
> JDBC en el hilo llamante; al probarlo sin `subscribeOn` vi en el log el hilo
> `reactor-http-nio-2`, que es el event loop de Netty"*).
>
> Estas mismas preguntas se te harán en la **defensa oral**.

---

## Datos

- **Nombre:** Steven Caluña
- **Cédula:**  1755620208
- **NN (dos últimos dígitos):** 08
- **Categoría asignada (según el último dígito):** Quinua

---

## Fase 1 — Configuración y perfiles

**1.1** ¿Qué archivo activa el perfil `prod` y qué línea exacta lo hace?

>El perfil prod se activa en el archivo application.properties en la linea :
>spring.profiles.active=prod

**1.2** Pega la línea del log de arranque donde se ve tu puerto y el perfil activo.

```
2026-07-31T08:34:21.852-05:00  INFO 20896 --- [agrosmart] [           main] com.espe.ExmFinal.ExmFinalApplication    : The following 1 profile is active: "prod"
2026-07-31T08:34:37.397-05:00  INFO 20896 --- [agrosmart] [           main] o.s.boot.reactor.netty.NettyWebServer : Netty started on port 8108 (http)
```

**1.3** ¿Qué habría pasado si dejabas `ddl-auto=create-drop` en lugar de `update`?
Responde pensando en tus datos sembrados.

>Hibernate elimina y vuelve a crear las tabla cada vez que inicia la aplicación y elimina las tablas cada vez que se finaliza la ejecución por lo que los productos se pierden en cada reinicio y tocaría insertarlos nuevamente.

**1.4** ¿Levantaste PostgreSQL con `compose.yaml` (Opción A) o con una instalación local
(Opción B)? ¿Qué ventaja tiene la que elegiste?

>Levanté PostgreSQL con compose.yaml ya que la ventaja es que no necesito instalar PostgreSQL dentro del computador y tampoco debo configurar manualmente la conexión ya que Spring Boot detecta el contenedor mediante Docker Compose Support y utiliza la base de datos que esta configurada dentro del proyecto

---

## Fase 2 — Persistencia con JPA/Hibernate

**2.1** ¿Cuál es el nombre exacto de tu tabla y de dónde salió ese nombre?

>Mi tabla se llama tbl_productos_base_08, el nombre salio de los dos ultimos digitos de mi cédula tal y como indica las instrucciones del examen Final

**2.2** Pega la salida de `psql -d agrosmart_db -c "\d tbl_productos_base_NN"` y
señala dónde se ve la restricción `unique` y el `length` de 120.


![img.png](img.png)

>El length de 120 está en nombre_producto porque aparece como: character varying(120) 
> 
> La restricción unique se observa en la sección Indexes: "ukox39238wnp4aeoyla3jaab9q" UNIQUE CONSTRAINT, btree (nombre_producto) con esto vemos que nombre_producto tiene una restricción de valor unico.

**2.3** ¿Por qué usaste `BigDecimal` y no `double` para `precio_usd`? Relaciónalo con el
tipo que generó Hibernate en PostgreSQL.

>Se uso BigDecimal ya que representa de mejor manera los valores monetarios con precisión y evita errores de redondeo. Hibernate lo mapea en PostgreSQL como numeric(10,2)

**2.4** ¿Cómo hiciste idempotente tu siembra y qué pasaría en el segundo arranque si no
lo fuera? (piensa en la restricción `unique` de `nombre_producto`)

>La siembra de datos se lo realizo en DataInitializer en el cual se le agrego una condicion de control:if(repository.count() == 0) esto nos sirve para verificar si la tabla se encuentra vacía antes de insertar los productos 
>
>Con esto podemos decir que la operación sea idempotente porque al reiniciar la aplicación no vuelve a insertar datos existentes. 
> 
>Si no se utiliza la validación en cada arranque se inserta nuevamente los mismos datos debido a que nombre_producto tiene una restricción unique daría un error de duplicidad

---

## Fase 3 — Modelo inmutable y lógica funcional

**3.1** ¿Por qué tienes **dos** clases (`ProductoEntity` y `Producto`) en lugar de una?
¿Qué te impide hacer inmutable directamente la entidad de Hibernate?

>Se tiene las dos clases ya que se utilizo una arquitectura por capas ya que ProductoEntity representa la tabla de PostgreSQL mientras que Producto representa el modelo de negocio inmutable. 
> 
> No puedo hacer completamente inmutable ProductoEntity porque Hibernate necesita que sus atributos sean mutables eso quiere decir que tengan setters , necesita un constructor por defecto y también debe tener reflexion para realizar operaciones como cargar entidades desde la base de datos, actualizar registros y gestionar el ciclo de vida de persistencia.

**3.2** Escribe el código exacto de **tus dos** copias defensivas e indica en qué línea
está cada una.

```java
/Primera copia defensiva/
/Se encentra en el archivo Producto.java(Linea 32 y 33), dentro del constructor./
        
this.correosNotificacion =
        new ArrayList<>(correosNotificacion);

```

```java
/Segunda copia defensiva/

/Se encuentra en el archivo Producto.java(Linea 59 y 60), dentro del método getCorreosNotificacion().

return Collections.unmodifiableList(
        new ArrayList<>(correosNotificacion)
);
```
**3.3** ¿Por qué la copia defensiva **solo en el getter** no sería suficiente? Describe
el ataque concreto que quedaría abierto sobre **tu** clase.

>Si no se realizara la copia defensiva en el constructor y solo estuviera implementada en el getter  el objeto Producto no sería completamente inmutable ya que quedaria expuesto a modificaciones externas durante su construccion lo que altera indirectamente el estado interno del Producto.

**3.4** ¿Cómo implementaste `A_MAYUSCULAS` para no mutar el `Producto` recibido?

```java
public static final Function<Producto, Producto> A_MAYUSCULAS =
        producto ->
                new Producto(
                        producto.getId(),
                        producto.getNombre().toUpperCase(),
                        producto.getCategoria(),
                        producto.getPrecioUsd(),
                        producto.getCorreosNotificacion()
                );
```

---

## Fase 4 — Servicio reactivo y aislamiento del bloqueo

**4.1** Pega tu método `obtenerProductosComercializables()` completo.

```java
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

```

**4.2** ¿Qué pasa **exactamente** si eliminas
`.subscribeOn(Schedulers.boundedElastic())` de ese método? Si lo probaste, indica qué
hilo aparecía en el log antes y después.

>Si se elimina .subscribeOn la consulta: repository.findAll() se ejecuta en el mismo hilo donde WebFlux acepta la petición lo que provoca que una operación bloqueante de JPA pueda bloquear el hilo encargado de atender solicitudes HTTP

**4.3** ¿Por qué `Mono.fromCallable(...)` y no `Mono.just(repository.findAll())`?
(pista: cuándo se ejecuta cada uno)

>Se utiliza Mono.fromCallable porque este llama ala base de datos cuando el mono tiene una suscripción y en cambio Mono.just ejecuta repository.findAll() y depues coloca el resultado dentro del Mono por esto Mono.just() no es el mas adecuado para operaciones bloqueantes

**4.4** En **tu** código, ¿dónde usaste `defaultIfEmpty` y dónde `switchIfEmpty`, y por
qué no son intercambiables en esos dos lugares?

>En obtenerProductosComercializables() utilicé:
> .defaultIfEmpty(PRODUCTO_GENERICO)
> 
> En buscarPorId() utilicé:
> .switchIfEmpty(Mono.error(new ProductoNoEncontradoException(id)))
> 
> No son intercambiables ya que defaultIfEmpty esta la lista de productos comercializables el cual nos devuelve un valor alternativo y en switchIfEmpty se realiza la búsqueda por ID y nos cambia el flujo vacio por un error

**4.5** ¿Por qué `doOnNext` no sirve para transformar el elemento, si aparentemente
"recibe" el producto?

>doOnNext no sirve para transformar elementos ya que solo ejecuta para registrar la información del producto y mantiene el mismo objeto en el flujo.

---

## Fase 5 — Módulo de IA con LangChain4j

**5.1** Pega tu interfaz `AgroSmartAIService` completa.

```java
package com.espe.ExmFinal.service;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;


@AiService
public interface AgroSmartAIService {


    @UserMessage("""
            Redacta una frase publicitaria de maximo 100 caracteres
            para vender {{producto}} dirigido a {{audiencia}}.
            """)
    String generarPublicidad(
            @V("producto") String producto,
            @V("audiencia") String audiencia
    );

}

```

**5.2** ¿Qué hace `@V("producto")` y qué pasaría si lo quitaras dejando solo el
parámetro?

>@V("producto") indica qué variable se debe reemplazar con el valor recibido en ese parámetro del metodo
> 
>Si se elimina @V("producto"):no se tiene garantizado el nombre de la variable que debe asociar con {{producto}} esto puede producir un error al ejecutar la llamada.

**5.3** ¿En qué archivo y con qué líneas configuraste el modelo? ¿Por qué **no** hizo
falta declarar un `@Bean`?

>El modelo se configuró en el archivo: application-prod.properties 
> 
> Las lineas que se configuro son:
```java
langchain4j.open-ai.chat-model.api-key=demo
langchain4j.open-ai.chat-model.model-name=gpt-4o-mini
langchain4j.open-ai.chat-model.timeout=30s
```
> 
>No se declaró @Bean porque se utilizó la autoconfiguración automatica de LangChain4j con Spring Boot mediante @AiService

**5.4** ¿Por qué la llamada a la IA también necesita `boundedElastic`, si no es una
consulta a base de datos?

>Aunque no es una consulta una base de datos este realiza una comunicación HTTP hacia un proveedor IA siendo esta una operación de entrada y salida bloqueante por red
> 
**5.5** Si tu proveedor devolvió un error durante el examen, pega el mensaje real y la
respuesta que produjo tu `onErrorResume`.

```

```

---

## Fase 6 — API reactiva con WebFlux

**6.1** Pega la salida real de tus cuatro `curl`.

```
curl http://localhost:8108/api/productos

Advertencia de seguridad: riesgo de ejecución de script
Invoke-WebRequest analiza el contenido de la página web. El código de script de la página web se puede ejecutar cuando se analiza la página.
      ACCIÓN RECOMENDADA:
      Usa el modificador -UseBasicParsing para evitar la ejecución de código de script.

      ¿Quieres continuar?
    
[S] Sí  [O] Sí a todo  [N] No  [T] No a todo  [U] Suspender  [?] Ayuda (el valor predeterminado es "N"): s


StatusCode        : 200
StatusDescription : OK
Content           : [{"id":1,"nombre":"QUINUA BLANCA","categoria":"Quinua","precioUsd":12.50,"correosNotificacion":["ventas@exm.com"]},{"id":2,"nombre":"QUINUA ROJA 
                    ","categoria":"Quinua","precioUsd":15.75,"correosNotifi...
RawContent        : HTTP/1.1 200 OK
                    transfer-encoding: chunked
                    Content-Type: application/json
                    
                    [{"id":1,"nombre":"QUINUA BLANCA","categoria":"Quinua","precioUsd":12.50,"correosNotificacion":["ventas@exm.com"]},{"id":...
Forms             : {}
Headers           : {[transfer-encoding, chunked], [Content-Type, application/json]}
Images            : {}
InputFields       : {}
Links             : {}
ParsedHtml        : mshtml.HTMLDocumentClass                                                                                                                                        
RawContentLength  : 340                                                     
```
```
curl http://localhost:8108/api/productos/1

Advertencia de seguridad: riesgo de ejecución de script
Invoke-WebRequest analiza el contenido de la página web. El código de script de la página web se puede ejecutar cuando se analiza la página.
      ACCIÓN RECOMENDADA:
      Usa el modificador -UseBasicParsing para evitar la ejecución de código de script.

      ¿Quieres continuar?
    
[S] Sí  [O] Sí a todo  [N] No  [T] No a todo  [U] Suspender  [?] Ayuda (el valor predeterminado es "N"): s


StatusCode        : 200
StatusDescription : OK
Content           : {"id":1,"nombre":"Quinua Blanca","categoria":"Quinua","precioUsd":12.50,"correosNotificacion":["ventas@exm.com"]}
RawContent        : HTTP/1.1 200 OK
                    Content-Length: 113
                    Content-Type: application/json
                    
                    {"id":1,"nombre":"Quinua Blanca","categoria":"Quinua","precioUsd":12.50,"correosNotificacion":["ventas@exm.com"]}
Forms             : {}
Headers           : {[Content-Length, 113], [Content-Type, application/json]}
Images            : {}
InputFields       : {}
Links             : {}
ParsedHtml        : mshtml.HTMLDocumentClass
RawContentLength  : 113
```
```
curl -i http://localhost:8108/api/productos/9999

cmdlet Invoke-WebRequest en la posición 1 de la canalización de comandos
Proporcione valores para los parámetros siguientes:
Uri: 
curl : No se encuentra la unidad. No existe ninguna unidad con el nombre 'http'.
En línea: 1 Carácter: 1
+ curl -i http://localhost:8108/api/productos/9999
+ ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    + CategoryInfo          : ObjectNotFound: (http:String) [Invoke-WebRequest], DriveNotFoundException
    + FullyQualifiedErrorId : DriveNotFound,Microsoft.PowerShell.Commands.InvokeWebRequestCommand
 
```
```
url "http://localhost:8108/api/agrosmart/publicidad?producto=Quinua%20Orgánica&audiencia=Tiendas%20Saludables"

Advertencia de seguridad: riesgo de ejecución de script
Invoke-WebRequest analiza el contenido de la página web. El código de script de la página web se puede ejecutar cuando se analiza la página.
      ACCIÓN RECOMENDADA:
      Usa el modificador -UseBasicParsing para evitar la ejecución de código de script.

      ¿Quieres continuar?
    
[S] Sí  [O] Sí a todo  [N] No  [T] No a todo  [U] Suspender  [?] Ayuda (el valor predeterminado es "N"): s


StatusCode        : 200
StatusDescription : OK
Content           : "Nutre tu salud con nuestra Quinua Orgánica: sabor auténtico y energía pura para tu vida."
RawContent        : HTTP/1.1 200 OK
                    Content-Length: 93
                    Content-Type: text/plain;charset=UTF-8
                    
                    "Nutre tu salud con nuestra Quinua Orgánica: sabor auténtico y energía pura para tu vida."
Forms             : {}
Headers           : {[Content-Length, 93], [Content-Type, text/plain;charset=UTF-8]}
Images            : {}
InputFields       : {}
Links             : {}
ParsedHtml        : mshtml.HTMLDocumentClass
RawContentLength  : 93

```

**6.2** ¿Cómo lograste que el id inexistente responda **404** y no 500?

>

**6.3** ¿Qué pasaría si tu controlador devolviera `List<Producto>` en lugar de
`Flux<Producto>`? ¿Seguiría compilando? ¿Seguiría siendo no bloqueante?

>Si ,el proyecto podría seguir compilando si el método devuelve un List<Producto> y el servicio también devuelve una lista 
> 
>No puede seguir siendo no bloqueante ya que retorna un List<Producto> lo que obliga  a tener todos los elementos disponibles antes de responder lo que implica que sea un procesamiento tradicional y bloqueante

---

## Fase 7 — Pruebas unitarias

**7.1** Pega la salida real de tus pruebas (`./mvnw test` o `./gradlew test`).

```
BUILD SUCCESSFUL in 2s
4 actionable tasks: 4 up-to-date
Consider enabling configuration cache to speed up this build: https://docs.gradle.org/9.5.1/userguide/configuration_cache_enabling.html
```

**7.2** ¿Cuántos productos espera tu `expectNextCount(...)` y por qué ese número
concreto? Relaciónalo con tu semilla.

>Mi prueba espera 3 productos, como se indica en:
```
StepVerifier.create(flujo)
.expectNextCount(3)
.verifyComplete();
```
>Esto se debe a que la semilla de prueba contiene cinco productos:

>Quinua Blanca
> 
>Quinua Roja
> 
>Quinua Negra 
> 
> Quinua Sin Precio 
> 
>Quinua Sin Correos

**7.3** ¿Por qué mockeaste `ProductoRepository` en lugar de dejar que la prueba consulte
PostgreSQL?

> Se Mockeo utilizando Mockito para aislar la unidad de código que está bajo prueba y probar unicamente su comportamiento sin depender de una base de datos real.
> 
>Mockear el repositorio ayuda que los test sean muy rapidos ya que los datos son independientes de la base de datos

**7.4** ¿Qué demuestra `assertNotSame` que `assertEquals` **no** demuestra en tu prueba
de copia defensiva?

>assertNotSame demuestra que la lista utilizada por el objeto Producto no es la misma instancia que la lista original recibida en el constructor en cambio assertEquals compara que el contenido sea igual pero no verifica si ambas variables apuntan al mismo objeto en memoria. 
> 
>En mi prueba  se comprueba que existe una copia defensiva ya que el objeto Producto almacena una lista diferente de la original.

**7.5** ¿Por qué una prueba de un `Flux` que no llama a `verifyComplete()` (o a
`verify()`) no está probando nada?

>Los flux y Mono son perezosos por lo que  StepVerifier actúa como un suscriptor: sin un método terminal como verifyComplete() o verify(), el flujo reactivo no se suscribe ni se ejecuta por lo que la prueba finalizaría de inmediato.

---

## Fase 8 — Integración y cierre

**8.1** Pega tu `git log --oneline --graph --all`.

```
git log --oneline --graph --all
* 3e6bd9f (HEAD -> feature/pruebas, origin/feature/pruebas) test: agrega pruebas del modelo, logica funcional, flujo reactivo e ia
* ea48b65 (origin/feature/api-reactiva, feature/api-reactiva) feat: expone endpoints reactivos y de publicidad
* a8fce75 (origin/feature/ia-langchain4j, feature/ia-langchain4j) feat: integra langchain4j para publicidad de productos
* e7419db (origin/feature/servicio-reactivo, feature/servicio-reactivo) feat: implementa servicio reactivo con boundedElastic y operadores
* 8b20d22 (origin/feature/modelo-inmutable, feature/modelo-inmutable) feat: agrega modelo inmutable de producto y logica funcional
* 683091a (origin/feature/persistencia-jpa, feature/persistencia-jpa) feat: agrega entidad jpa de productos y siembra de datos
* 9becd3f (origin/feature/config-perfiles, feature/config-perfiles) chore: configura perfil prod con postgresql y puerto propio
*   694e932 (origin/main, main) chore: inicializa proyecto agrosmart con webflux, jpa y langchain4j
|\  
| * 1302f47 chore: registra identidad del examen
| * 6c96824 Initial commit
* 1445e4f chore: inicializa proyecto agrosmart con webflux, jpa y langchain4j
```

**8.2** ¿Qué fase te tomó más tiempo del previsto y por qué?

>La fase 7 debido a que no entiendo aun al 100% lo que son como realizar las pruebas unitarias 

**8.3** Si tuvieras 30 minutos más, ¿qué mejorarías **primero** de tu entrega y por qué
esa y no otra?

>Mejoraria la fase 6 ya que debido al trabajo no tuve el tiempo necesario para resolverlo de mejor manera ya que me quedo una falencia que no pude solventar

**8.4** Declara honestamente qué herramientas consultaste durante el examen
(documentación, apuntes, asistentes de IA) y para qué. **Esta declaración no descuenta
puntaje**; su omisión o falsedad sí constituye falta de honestidad académica.

>Utilice las grabaciones del aula , paginas web y tambien la IA mas que todo la IA la utilice cuando no podia encontrar los errores que tenia al momento de compilar el proyecto
