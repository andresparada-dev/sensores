class Sensor {

    private String id;
    private String ubicacion;
    private boolean activo;

    public Sensor(String id, String ubicacion) {
        this.id = id;
        this.ubicacion = ubicacion;
        this.activo = false;
    }

    public void activar() {
        activo = true;
    }

    public void desactivar() {
        activo = false;
    }
}