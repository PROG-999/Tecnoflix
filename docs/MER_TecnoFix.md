# Modelo Entidad-Relación (MER) — TecnoFix (3FN)

## Diagrama Entidad-Relación

Versión gráfica: `MER_TecnoFix.png`

![MER TecnoFix](MER_TecnoFix.png)

Versión en texto:

```
+----------------------+          +----------------------------------+
|     TIPO_EQUIPO      |          |             CLIENTE              |
+----------------------+          +----------------------------------+
| PK id_tipo (INT)     |          | PK id_cliente (INT, AUTO_INC)    |
| UQ descripcion (V30) |          | UQ rut (VARCHAR(10))             |
+----------+-----------+          |    nombre_completo (VARCHAR(100))|
           | 1                    |    telefono (CHAR(9))            |
           |                      +----------------+-----------------+
           |                                       | 1
           | N                                     |
+----------+---------------------------------------+-----------------+
|                               EQUIPO                               |
+--------------------------------------------------------------------+
| PK id (INT, AUTO_INCREMENT)                                        |
| FK id_tipo (INT) ---------> TIPO_EQUIPO(id_tipo)                   |
| UQ numero_serie (VARCHAR(6))                                       |
|    marca (VARCHAR(50))                                             |
|    modelo (VARCHAR(50))                                            |
|    anio_lanzamiento (INT)                                          |
|    enciende (BOOLEAN)                                              |
| FK id_estado (INT) -------> ESTADO_EQUIPO(id_estado)               |
| FK id_cliente (INT) ------> CLIENTE(id_cliente)                    |
|    almacenamiento_gb (INT, NULL)   -- Atributo específico Smartphone|
|    pantalla_rota (BOOLEAN, NULL)   -- Atributo específico Smartphone|
|    ram_gb (INT, NULL)              -- Atributo específico Notebook  |
|    tipo_disco (VARCHAR(3), NULL)   -- Atributo específico Notebook  |
|    generacion (VARCHAR(10), NULL)  -- Atributo específico Consola   |
|    incluye_controles (BOOL, NULL)  -- Atributo específico Consola   |
+----------------------------------+---------------------------------+
                                   | N
                                   |
                                   | 1
                        +----------+-----------+
                        |    ESTADO_EQUIPO     |
                        +----------------------+
                        | PK id_estado (INT)   |
                        | UQ descripcion (V30) |
                        +----------------------+
```

## Cardinalidades y Normalización (3FN)
1. **CLIENTE (1) — (N) EQUIPO:** Un cliente puede registrar varios equipos (hasta 2 según regla de negocio R2); cada equipo pertenece exactamente a un cliente (`id_cliente`).
2. **TIPO_EQUIPO (1) — (N) EQUIPO:** Catálogo normalizado (`1: Smartphone`, `2: Notebook`, `3: Consola`) que evita redundancia de texto en `equipo`.
3. **ESTADO_EQUIPO (1) — (N) EQUIPO:** Catálogo normalizado (`1: Ingresado`, `2: En diagnóstico`, `3: Reparado`, `4: Entregado`) que evita dependencias transitivas.
4. **Estrategia de Herencia en Tabla Única:** `equipo` almacena los atributos comunes de `Equipo` y las columnas específicas nulables de sus subclases (`Smartphone`, `Notebook`, `Consola`), con restricciones `CHECK` y claves únicas (`numero_serie`, `rut`).
5. **Integridad en la base de datos:** además de las claves y los rangos, el script define `ck_equipo_formato_serie` (4 letras + 2 dígitos para Smartphone y Consola; 2 letras + 4 dígitos para Notebook) y `ck_equipo_datos_propios` (cada tipo completa solo sus columnas propias y deja en `NULL` las de los otros tipos).
