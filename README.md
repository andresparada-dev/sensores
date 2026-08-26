# Red de Sensores IoT — POO en Java

Implementación del caso práctico de la guía *"Diseño de una red de sensores IoT con POO en Java"*.

## Estructura del proyecto

```
src/
├── Sensor.java              (clase abstracta)
├── SensorTemperatura.java
├── SensorHumedad.java
├── SensorCalidadAire.java
├── SensorLuminosidad.java   (reto final)
├── Lectura.java
├── Zona.java
├── EstacionMonitoreo.java
├── ServicioEnvioDatos.java
└── Main.java
```

## Cómo ejecutar

```bash
cd src
javac Main.java
java Main
```

---

## Respuestas a los retos de la guía

### Reto 1 — Primer reto (sección 6)

**Pregunta:** ¿Qué debería ocurrir cuando ejecutamos `sensor.activar()`?

**Respuesta:** El atributo interno `activo` cambia a `true`. Ver [`Sensor.java`](src/Sensor.java):

```java
public void activar() {
    activo = true;
}
```

### Reto 2 — Probar el polimorfismo (sección 50)

**Pregunta:** ¿Por qué el `for` no necesita saber que existe `SensorLuminosidad`?

**Respuesta:** Porque el `for` recorre una `List<Sensor>` y solo conoce el contrato de la clase abstracta `Sensor` (el método `leer()`). No le importa qué subclase concreta hay detrás de cada referencia; en tiempo de ejecución, Java decide automáticamente qué implementación de `leer()` invocar según el objeto real. Por eso se puede agregar `SensorLuminosidad` sin tocar ese código — ver [`Main.java`](src/Main.java), el bucle `for (Sensor sensor : sensores)`.

### Reto 3 — Identificar relaciones (sección 51)

| Caso | Relación | Por qué |
|---|---|---|
| A: `Sensor → ServicioEnvioDatos` | **Dependencia** | El sensor solo usa el servicio momentáneamente (como parámetro) para enviar datos; no lo mantiene como parte de su estado. |
| B: `Zona → Sensor` | **Agregación** | La zona agrupa sensores, pero un sensor puede existir y ser trasladado aunque la zona desaparezca. |
| C: `Sensor → Lectura` | **Composición** | Una lectura pertenece a un sensor concreto; fuera de ese sensor no tiene sentido como concepto del modelo. |
| D: `Sensor ↔ EstacionMonitoreo` | **Asociación** | Ambos objetos existen de forma independiente; solo están relacionados. |

### Reto 4 — ¿Qué concepto estoy viendo? (sección 52)

| Fragmento | Concepto |
|---|---|
| `private String id;` | **Encapsulación** |
| `abstract double leer();` | **Abstracción** (método abstracto) |
| `class SensorHumedad extends Sensor` | **Herencia** |
| `@Override public double leer() { return 67.2; }` | **Sobreescritura** |
| `Sensor sensor = new SensorHumedad(...);` | **Polimorfismo** |

---

## Autoevaluación final (sección 64)

### Fundamentos

- **¿Qué es una clase?** Un molde que describe qué atributos y métodos tendrán los objetos creados a partir de ella.
- **¿Qué es un objeto?** Una instancia concreta de una clase, con su propio estado independiente.
- **¿Diferencia entre atributo y método?** El atributo guarda un dato (estado); el método define un comportamiento (acción).
- **¿Qué representa el estado de un objeto?** Los valores actuales de sus atributos en un momento dado.

### Pilares

- **¿Qué problema resuelve la abstracción?** Permite modelar solo lo esencial para el problema (p. ej. que un sensor "lee" un valor) sin preocuparse por los detalles internos/electrónicos de cada tipo de sensor.
- **¿Qué protege la encapsulación?** El estado interno del objeto (`id`, `ubicacion`, `activo`), evitando que se modifique directamente desde fuera sin pasar por un método controlado.
- **¿Por qué usamos herencia?** Para no repetir en cada sensor el código común (id, ubicación, activar/desactivar, lecturas) y reutilizarlo desde `Sensor`.
- **¿Qué significa polimorfismo?** Que el mismo mensaje (`leer()`) enviado a través de una referencia común (`Sensor`) produce comportamientos distintos según el objeto real que lo reciba.

### Abstracción y Java

- **¿Qué es una clase abstracta?** Una clase que no puede instanciarse directamente y que sirve como base para otras clases (`abstract class Sensor`).
- **¿Qué es un método abstracto?** Un método sin cuerpo (`abstract double leer();`) que obliga a cada subclase a proporcionar su propia implementación.
- **¿Puede instanciarse una clase abstracta directamente?** No. Por ejemplo, `new Sensor(...)` no es válido; solo se pueden instanciar sus subclases concretas.
- **¿Por qué la clase hija debe implementar el método abstracto?** Porque es un contrato: si no lo implementa, la subclase seguiría siendo abstracta y tampoco podría instanciarse.

### Sobreescritura

- **¿Qué significa `@Override`?** Indica explícitamente que el método está redefiniendo uno heredado, y permite que el compilador avise si la firma no coincide con ninguna de la clase padre.
- **¿Qué significa redefinir un método?** Dar una nueva implementación concreta en la subclase para un método ya declarado en la clase padre.
- **¿Qué debe mantenerse para una sobreescritura correcta?** La misma firma: nombre del método, parámetros y un tipo de retorno compatible.

### Polimorfismo

- **¿Qué significa `Sensor s = new SensorTemperatura()`?** Que la variable `s` tiene tipo de **referencia** `Sensor`, pero el objeto **real** almacenado en memoria es de tipo `SensorTemperatura`.
- **¿Cuál es el tipo de referencia?** `Sensor`.
- **¿Cuál es el tipo real del objeto?** `SensorTemperatura`.
- **¿Por qué `s.leer()` ejecuta el método de `SensorTemperatura`?** Porque Java resuelve las llamadas a métodos sobrescritos en tiempo de ejecución según el tipo real del objeto (enlace dinámico), no según el tipo de la referencia.

### Relaciones

- **¿Cuándo usar dependencia?** Cuando un objeto necesita a otro solo momentáneamente (por ejemplo como parámetro de un método) para realizar una acción, sin guardarlo como parte de su estado. Ejemplo: `Sensor.enviarLectura(ServicioEnvioDatos servicio)`.
- **¿Cuándo usar asociación?** Cuando dos objetos están relacionados y colaboran, pero ambos pueden existir de forma completamente independiente. Ejemplo: `EstacionMonitoreo` y `Sensor`.
- **¿Cómo diferenciar agregación y composición?** Con la prueba de destrucción: si al destruir el objeto "todo" la "parte" puede seguir existiendo con sentido propio, es agregación; si deja de tener sentido sin el todo, es composición.
- **¿Qué pregunta permite distinguirlas?** "Si destruyo el objeto padre, ¿la parte puede continuar existiendo independientemente dentro del modelo?"
- **¿Qué representa `◇`?** Agregación.
- **¿Qué representa `◆`?** Composición.

---

## Dónde está cada concepto en este proyecto

| Concepto | Ubicación |
|---|---|
| Abstracción | [`Sensor.java`](src/Sensor.java) — `abstract class Sensor`, `abstract double leer()` |
| Encapsulación | [`Sensor.java`](src/Sensor.java) — atributos `private` + getters |
| Herencia | `SensorTemperatura`, `SensorHumedad`, `SensorCalidadAire`, `SensorLuminosidad` — `extends Sensor` |
| Sobreescritura | Cada subclase de `Sensor` redefine `leer()` con `@Override` |
| Polimorfismo | [`Main.java`](src/Main.java) — `for (Sensor sensor : sensores)` |
| Composición | `Sensor` ◆ `Lectura` |
| Agregación | `Zona` ◇ `Sensor` |
| Asociación | `Sensor` — `EstacionMonitoreo` |
| Dependencia | `Sensor` - - -> `ServicioEnvioDatos` |
