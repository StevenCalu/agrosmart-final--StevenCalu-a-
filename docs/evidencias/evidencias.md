Arranque de la app mostrando perfil prod y tu puerto.
![img.png](img.png)

psql \d tbl_productos_base_NN y el SELECT.
![img_1.png](img_1.png)
-------------------------------
![img_2.png](img_2.png)

Salida de los 4 curl.
1. curl http://localhost:8108/api/productos
   ![img_3.png](img_3.png)

2.curl http://localhost:8108/api/productos/1
  ![img_4.png](img_4.png)

3.curl -i http://localhost:8108/api/productos/9999
![img_6.png](img_6.png)

4. curl "http://localhost:8108/api/agrosmart/publicidad?producto=Quinua%20Orgánica&audiencia=Tiendas%20Saludables"
![img_7.png](img_7.png)


Las pruebas en verde (./mvnw test o ./gradlew test).
![img_8.png](img_8.png)

git log --oneline --graph --all.
![img_9.png](img_9.png)