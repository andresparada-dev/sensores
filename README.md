# Red de Sensores IoT — POO en Java

Este proyecto es la implementación del caso práctico de la guía *"Diseño de una red de sensores IoT con POO en Java"*. La idea del ejercicio era ir armando, paso a paso, un pequeño sistema que simula una red de sensores ambientales (temperatura, humedad, calidad del aire y luminosidad) usando los pilares de la programación orientada a objetos.

## Estructura del proyecto

```
src/
├── Sensor.java              (clase abstracta, el molde base de todos los sensores)
├── SensorTemperatura.java
├── SensorHumedad.java
├── SensorCalidadAire.java
├── SensorLuminosidad.java   (sensor extra, agregado como reto final)
├── Lectura.java
├── Zona.java
├── EstacionMonitoreo.java
├── ServicioEnvioDatos.java
└── Main.java
```

## Cómo ejecutarlo

```bash
cd src
javac Main.java
java Main
```

Con eso se compilan todas las clases y corre la simulación completa: activa los sensores, imprime sus lecturas, las registra, las pasa por la estación de monitoreo y finalmente las "envía" mediante el servicio.

---

## Respuestas a los retos de la guía

### Reto 1 — Primer reto (sección 6)

**¿Qué debería pasar cuando ejecuto `sensor.activar()`?**

Que el atributo `activo` del sensor pase de `false` a `true`. Es literalmente lo que hace el método en [`Sensor.java`](src/Sensor.java):

```java
public void activar() {
    activo = true;
}
```

No hay nada más raro detrás: uno le manda el mensaje `activar()` al objeto y él mismo se encarga de cambiar su propio estado.

### Reto 2 — Probar el polimorfismo (sección 50)

**¿Por qué el `for` no necesita saber que existe `SensorLuminosidad`?**

Porque el `for` no está recorriendo "sensores de temperatura" ni "sensores de humedad" específicamente, está recorriendo una `List<Sensor>`. Para el `for`, todos son simplemente `Sensor`, y lo único que le importa es que cada uno sepa responder a `leer()`. No le interesa cómo lo hace por dentro cada tipo concreto.

Por eso, cuando agregué `SensorLuminosidad` a la lista en [`Main.java`](src/Main.java), no tuve que tocar ni una línea del bucle. Java, en tiempo de ejecución, se da cuenta solo de qué objeto real hay detrás de cada posición de la lista y ejecuta la versión de `leer()` que le corresponde. Eso es polimorfismo en la práctica.

### Reto 3 — Identificar relaciones (sección 51)

| Caso | Relación | Cómo lo pienso |
|---|---|---|
| A: `Sensor → ServicioEnvioDatos` | **Dependencia** | El sensor solo "pide prestado" el servicio para enviar un dato puntual (se lo pasan como parámetro), pero no lo guarda como parte de sí mismo. Apenas termina el método, esa relación se acaba. |
| B: `Zona → Sensor` | **Agregación** | Una zona agrupa sensores, pero si esa zona desaparece un sensor perfectamente podría seguir existiendo y hasta cambiarse a otra zona. No dependen el uno del otro para existir. |
| C: `Sensor → Lectura` | **Composición** | Una lectura no tiene sentido fuera de su sensor. Si el sensor deja de existir, esas lecturas ya no representan nada concreto dentro del modelo. |
| D: `Sensor ↔ EstacionMonitoreo` | **Asociación** | Se relacionan (la estación monitorea al sensor), pero ambos pueden vivir totalmente separados el uno del otro. |

### Reto 4 — ¿Qué concepto estoy viendo? (sección 52)

| Fragmento | Concepto |
|---|---|
| `private String id;` | Encapsulación — estoy protegiendo el dato de accesos directos desde afuera. |
| `abstract double leer();` | Abstracción / método abstracto — le estoy diciendo a las subclases "esto lo tienen que resolver ustedes". |
| `class SensorHumedad extends Sensor` | Herencia — `SensorHumedad` reutiliza todo lo que ya trae `Sensor`. |
| `@Override public double leer() { return 67.2; }` | Sobreescritura — acá es donde cada sensor cumple su propia versión del contrato. |
| `Sensor sensor = new SensorHumedad(...);` | Polimorfismo — la referencia es de un tipo, pero el objeto real es otro. |

---

## Autoevaluación final (sección 64)

Traté de responder esto como si me lo estuvieran preguntando en un examen oral, con mis propias palabras.

### Fundamentos

**¿Qué es una clase?** Un molde. Define qué información va a tener un objeto (atributos) y qué puede hacer (métodos), pero no es todavía "una cosa" concreta.

**¿Qué es un objeto?** Es lo que se crea a partir de ese molde con `new`. Cada objeto tiene sus propios valores, aunque venga de la misma clase.

**¿Diferencia entre atributo y método?** El atributo es un dato que el objeto guarda (por ejemplo `activo`), el método es una acción que el objeto puede ejecutar (por ejemplo `activar()`).

**¿Qué representa el estado de un objeto?** La "foto" de sus atributos en un momento dado. Un sensor con `activo = true` y otro con `activo = false` son el mismo tipo de objeto pero con estados distintos.

### Pilares

**¿Qué problema resuelve la abstracción?** Me deja enfocarme solo en lo que importa para el problema. No necesito modelar cómo funciona electrónicamente un sensor de temperatura, solo necesito que "sepa leer". Todo lo demás sobra para este ejercicio.

**¿Qué protege la encapsulación?** El estado interno del objeto. Si dejara los atributos públicos, cualquier parte del programa podría poner `activo = true` sin pasar por ningún control. Al marcarlos `private` y exponer solo métodos como `activar()`, el propio objeto decide cómo se puede cambiar su estado.

**¿Por qué usamos herencia?** Porque los cuatro sensores comparten un montón de cosas (id, ubicación, activarse, guardar lecturas). Sin herencia tendría que copiar y pegar ese código cuatro veces, y si un día cambio algo tendría que acordarme de cambiarlo en los cuatro lados.

**¿Qué significa polimorfismo?** Que puedo tratar a distintos tipos de objetos de la misma manera, a través de una referencia común, y cada uno responde a su manera. `leer()` significa algo distinto según si el sensor es de temperatura o de luz.

### Abstracción y Java

**¿Qué es una clase abstracta?** Una clase que no se puede instanciar directamente, sirve como base para que otras clases hereden de ella. `Sensor` es abstracta porque no tiene mucho sentido crear "un sensor genérico" que no sepa de qué tipo es.

**¿Qué es un método abstracto?** Un método sin cuerpo, solo la firma. Es como dejar una obligación pendiente para quien herede de la clase.

**¿Puede instanciarse directamente una clase abstracta?** No. `new Sensor(...)` ni compila.

**¿Por qué una clase hija debe implementar el método abstracto?** Porque si no lo hace, ella también quedaría "incompleta" y Java la obligaría a declararse abstracta también. Es la forma que tiene el lenguaje de asegurarse de que todos los sensores concretos sepan leer.

### Sobreescritura

**¿Qué significa `@Override`?** Es una anotación que le avisa al compilador "esto que sigue es una redefinición de un método heredado". Si me equivoco en el nombre o los parámetros, el compilador me lo marca como error en vez de dejarme crear un método nuevo por accidente.

**¿Qué significa redefinir un método?** Darle una implementación propia en la subclase a un método que ya existía en la clase padre.

**¿Qué debe mantenerse para que la sobreescritura sea correcta?** La firma tiene que calzar: mismo nombre, mismos parámetros, y un tipo de retorno compatible.

### Polimorfismo

**¿Qué significa `Sensor s = new SensorTemperatura()`?** Que estoy usando una caja llamada `Sensor` para guardar un objeto que en realidad es un `SensorTemperatura`.

**¿Cuál es el tipo de referencia?** `Sensor`.

**¿Cuál es el tipo real del objeto?** `SensorTemperatura`.

**¿Por qué `s.leer()` ejecuta el método de `SensorTemperatura`?** Porque Java, al momento de ejecutar, mira qué objeto hay *de verdad* en memoria, no qué tipo de variable lo está apuntando. Eso se llama enlace dinámico.

### Relaciones

**¿Cuándo uso dependencia?** Cuando un objeto necesita a otro solo por un momento, para hacer algo puntual, sin quedarse con una referencia permanente a él.

**¿Cuándo uso asociación?** Cuando dos objetos colaboran pero ninguno depende del otro para existir.

**¿Cómo diferencio agregación de composición?** Me imagino que destruyo al objeto "padre" y me pregunto si la parte sigue teniendo sentido sola. Si sí, es agregación. Si no, es composición.

**¿Cuál es la pregunta clave para distinguirlas?** "Si destruyo el objeto padre, ¿la parte puede seguir existiendo por su cuenta dentro del modelo?"

**¿Qué representa `◇`?** Agregación.

**¿Qué representa `◆`?** Composición.

---

## Diagrama de clases

```text
                                RedIoT
                                  │
                                  │ agrega
                                  ▼
                        ┌───────────────────────┐
                        │         Zona          │
                        │───────────────────────│
                        │ - nombre: String      │
                        │ - sensores: List      │
                        │───────────────────────│
                        │ + agregarSensor()     │
                        └───────────┬───────────┘
                                    ◇
                                    │  agregación
                                    ▼
                        ┌───────────────────────┐
                        │  Sensor  <<abstract>>  │
                        │───────────────────────│
                        │ - id: String          │
                        │ - ubicacion: String   │
                        │ - activo: boolean     │
                        │ - lecturas: List      │
                        │───────────────────────│
                        │ + activar()           │
                        │ + desactivar()        │
                        │ + abstract leer()     │
                        │ + registrarLectura()  │
                        │ + enviarLectura()     │
                        │ + getId()             │
                        │ + getUbicacion()      │
                        │ + isActivo()          │
                        └───────────┬───────────┘
                                    │
              ┌──────────────┬──────┴──────┬──────────────┐
              │              │             │              │
              ▼              ▼             ▼              ▼
    ┌─────────────────┐┌─────────────┐┌─────────────────┐┌──────────────────┐
    │SensorTemperatura ││SensorHumedad││SensorCalidadAire││SensorLuminosidad │
    │──────────────────││─────────────││─────────────────││──────────────────│
    │ + leer(): 24.5   ││+leer(): 67.2││ + leer(): 42.0  ││ + leer(): 850.0  │
    └─────────────────┘└─────────────┘└─────────────────┘└──────────────────┘

    Sensor
       ◆
       │  composición
       ▼
    ┌───────────────────────┐
    │        Lectura        │
    │───────────────────────│
    │ - valor: double       │
    │───────────────────────│
    │ + getValor()          │
    └───────────────────────┘

    Sensor ───────────────── EstacionMonitoreo      asociación
    Sensor - - - - - - - - > ServicioEnvioDatos     dependencia
```

### Leyenda

| Símbolo | Relación |
|---|---|
| `▼` (flecha sólida, hacia abajo) | Herencia (`extends`) |
| `◇──` | Agregación |
| `◆──` | Composición |
| `────` | Asociación |
| `- - ->` | Dependencia |

---

## Dónde está cada concepto en el código

| Concepto | Dónde lo encuentro |
|---|---|
| Abstracción | [`Sensor.java`](src/Sensor.java) — `abstract class Sensor`, `abstract double leer()` |
| Encapsulación | [`Sensor.java`](src/Sensor.java) — atributos `private` con sus getters |
| Herencia | `SensorTemperatura`, `SensorHumedad`, `SensorCalidadAire`, `SensorLuminosidad` — todas con `extends Sensor` |
| Sobreescritura | Cada subclase de `Sensor` redefine `leer()` con `@Override` |
| Polimorfismo | [`Main.java`](src/Main.java) — el `for (Sensor sensor : sensores)` |
| Composición | `Sensor` ◆ `Lectura` |
| Agregación | `Zona` ◇ `Sensor` |
| Asociación | `Sensor` — `EstacionMonitoreo` |
| Dependencia | `Sensor` - - -> `ServicioEnvioDatos` |
