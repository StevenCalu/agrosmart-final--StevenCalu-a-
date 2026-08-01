# 🌾 Universidad de las Fuerzas Armadas ESPE

## Examen Final Práctico — Programación Avanzada


### Semilla personal

Mi semilla personal se calculo con los dos ultimos digitos de mi cedula (08)

| # | Parámetro | Cómo se obtiene | Mi valor |
|:---:|-----------|-----------------|----------|
| — | `NN` | los 2 últimos dígitos de mi cédula |08 |
| 1 | Nombre de la tabla | `tbl_productos_base_` + `NN` | tbl_productos_base_08|
| 2 | Puerto | `81` + `NN` | 8108|
| 3 | Categoría | según el **último dígito** (tabla de abajo) | Quinua|
| — | Audiencia para el prompt de IA | según la categoría | tiendas de alimentación saludable|
---

### Instrucciones de ejecucion
1. Se abre el proyecto dentro de intelliJ IDEA
2. Abrimos una terminal
3. dentro del terminal primero nos iremos ala carpeta donde esta todo con el comando cd ExmFinal
4. Una vez en la carpeta ExmFinal iniciaremos el proyecto con el comando ./gradlew bootRun

### Tabla de endpoints
|                                                                                                        Curl                                                                                                         | Realiza               | Salida | 
|:-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------:|-----------------------|----|
|                                                                                         http://localhost:8108/api/productos                                                                                         | Obtener productos     |     `{"id":1,"nombre":"QUINUA BLANCA","categoria":"Quinua","precioUsd":12.50,"correosNotificacion":["ventas@exm.com"]},{"id":2,"nombre":"QUINUA ROJA 
                                                                              ","categoria":"Quinua","precioUsd":15.75,"correosNotifi`                                                                               |
|                                                                                        http://localhost:8108/api/productos/1                                                                                        | Buscar ID 1           | `{"id":1,"nombre":"Quinua Blanca","categoria":"Quinua","precioUsd":12.50,"correosNotificacion":["ventas@exm.com"]}` | 
|                                                                                      http://localhost:8108/api/productos/9999                                                                                       | Busqueda inexistente  | `curl : No se encuentra la unidad. No existe ninguna unidad con el nombre
|                                                      http://localhost:8108/api/agrosmart/publicidad?producto=Quinua%20Orgánica&audiencia=Tiendas%20Saludables"                                                      | Texto Generado por IA | "Nutre tu salud con nuestra Quinua Orgánica: sabor auténtico y energía pura para tu vida."

### Justificación de cada operador reactivo
* fromCallable se utiliza porque repository.findAll() de JPA es una operación bloqueante
* subscribeOn se utilizo porque cambia el hilo donde se ejecuta la operación bloqueante
* boundedElastic puede tener acceso a BD asi evita el bloqueo del hilo de WebFlux
* flatMapMany convierte el Mono<List<ProductoEntity>> que se obtuvo de la Base de Datos en un Flux<ProductoEntity> lo que nos permite procesar cada producto
* se utilizo map para que transforme cada entidad JPA en un objeto del dominio Producto
* se utilizo map ya que este convierte los datos a mayusculas
* Se utilizo filter para descartar los productos que no cumplen la regla propuesta
* Se utilizo doOnNext para registrar la informacion
* se utilizo defaultIfEmpty para poder generar un producto generico cuando ningun producto pasa el filtro
* se utilizo fromCallable porque repository.findById() de JPA es una operación bloqueante
* Se utiliza subscribeOn para ejcutar la consulta de base de datos en un hilo para operaciones bloqueantes y no bloquea WebFlux
* se utilizo flatMap para convertir el Optional retornado por JPA en un Mono
* se utilizo map para convertir la entidad de persistencia ProductoEntity
* se utilizo switchIfEmpty para devolver un error controlado cuando no se encuentra ningun producto



















