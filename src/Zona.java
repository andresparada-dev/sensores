import java.util.ArrayList;
import java.util.List;

class Zona {

    private String nombre;
    private List<Sensor> sensores;

    public Zona(String nombre) {
        this.nombre = nombre;
        this.sensores = new ArrayList<>();
    }

    public void agregarSensor(Sensor sensor) {
        sensores.add(sensor);
    }
}
