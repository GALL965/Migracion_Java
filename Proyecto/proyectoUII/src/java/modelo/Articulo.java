package modelo;

import java.io.Serializable;
import java.util.Date;
import java.util.Vector;

public class Articulo implements Serializable {
    private static final long serialVersionUID = 1L;
    private String clave;
    private String nombre;
    private String marca;
    private Date fechaSalida;
    private String tipo;
    private float precio;
    private int existencia;
    private String requisitosHW;
    private String requisitosSW;
    private String descripcion;
    private String imagen;
    private int bajaLogica;
    transient AccesoDatos oAD;

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public Date getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(Date fechaSalida) { this.fechaSalida = fechaSalida; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public float getPrecio() { return precio; }
    public void setPrecio(float precio) { this.precio = precio; }
    public int getExistencia() { return existencia; }
    public void setExistencia(int existencia) { this.existencia = existencia; }
    public String getRequisitosHW() { return requisitosHW; }
    public void setRequisitosHW(String requisitosHW) { this.requisitosHW = requisitosHW; }
    public String getRequisitosSW() { return requisitosSW; }
    public void setRequisitosSW(String requisitosSW) { this.requisitosSW = requisitosSW; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public int getBajaLogica() { return bajaLogica; }
    public void setBajaLogica(int bajaLogica) { this.bajaLogica = bajaLogica; }

    public Articulo[] buscarTodos() throws Exception {
        String query = "select clave, nombre, marca, fechaSalida, tipo, precio, existencia, "
                + "requisitosHW, requisitosSW, descripcion, imagen, bajaLogica "
                + "from articulo where bajaLogica = 0 order by clave";
        Vector<Vector<Object>> filas = consultar(query);
        Articulo[] articulos = new Articulo[filas.size()];
        for (int i = 0; i < filas.size(); i++) {
            Vector<Object> fila = filas.elementAt(i);
            Articulo articulo = new Articulo();
            articulo.clave = (String) fila.elementAt(0);
            articulo.nombre = (String) fila.elementAt(1);
            articulo.marca = (String) fila.elementAt(2);
            articulo.fechaSalida = (Date) fila.elementAt(3);
            articulo.tipo = (String) fila.elementAt(4);
            articulo.precio = ((Number) fila.elementAt(5)).floatValue();
            articulo.existencia = ((Number) fila.elementAt(6)).intValue();
            articulo.requisitosHW = (String) fila.elementAt(7);
            articulo.requisitosSW = (String) fila.elementAt(8);
            articulo.descripcion = (String) fila.elementAt(9);
            articulo.imagen = (String) fila.elementAt(10);
            articulo.bajaLogica = ((Number) fila.elementAt(11)).intValue();
            articulos[i] = articulo;
        }
        return articulos;
    }

    public boolean buscar() throws Exception {
        if (clave == null || clave.isBlank()) {
            throw new Exception("Articulo.buscar: falta indicar clave");
        }
        String query = "select clave, nombre, marca, fechaSalida, tipo, precio, existencia, "
                + "requisitosHW, requisitosSW, descripcion, imagen, bajaLogica "
                + "from articulo where clave = ? and bajaLogica = 0";
        Vector<Vector<Object>> filas = consultar(query, clave);
        if (filas.size() != 1) {
            return false;
        }
        Vector<Object> fila = filas.elementAt(0);
        clave = (String) fila.elementAt(0);
        nombre = (String) fila.elementAt(1);
        marca = (String) fila.elementAt(2);
        fechaSalida = (Date) fila.elementAt(3);
        tipo = (String) fila.elementAt(4);
        precio = ((Number) fila.elementAt(5)).floatValue();
        existencia = ((Number) fila.elementAt(6)).intValue();
        requisitosHW = (String) fila.elementAt(7);
        requisitosSW = (String) fila.elementAt(8);
        descripcion = (String) fila.elementAt(9);
        imagen = (String) fila.elementAt(10);
        bajaLogica = ((Number) fila.elementAt(11)).intValue();
        return true;
    }

    public int insertar() throws Exception {
        if (imagen == null || imagen.isBlank()) {
            imagen = clave;
        }
        validarDatos(true);
        String query = "insert into articulo(clave, nombre, marca, fechaSalida, tipo, precio, existencia, "
                + "requisitosHW, requisitosSW, descripcion, imagen, bajaLogica) "
                + "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)";
        return ejecutar(query, clave, nombre, marca, new java.sql.Date(fechaSalida.getTime()), tipo,
                precio, existencia, requisitosHW, requisitosSW, descripcion, imagen);
    }

    public int modificar() throws Exception {
        validarDatos(false);
        String query = "update articulo set nombre = ?, marca = ?, fechaSalida = ?, tipo = ?, precio = ?, "
                + "existencia = ?, requisitosHW = ?, requisitosSW = ?, descripcion = ?, imagen = ?, "
                + "bajaLogica = ? where clave = ?";
        return ejecutar(query, nombre, marca, new java.sql.Date(fechaSalida.getTime()), tipo, precio,
                existencia, requisitosHW, requisitosSW, descripcion, imagen, bajaLogica, clave);
    }

    public int eliminar() throws Exception {
        if (clave == null || clave.isBlank()) {
            throw new Exception("Articulo.eliminar: falta indicar clave");
        }
        return ejecutar("update articulo set bajaLogica = 1 where clave = ?", clave);
    }

    private void validarDatos(boolean permiteExistenciaCero) throws Exception {
        if (clave == null || clave.isBlank() || nombre == null || nombre.isBlank()
                || marca == null || marca.isBlank() || fechaSalida == null || tipo == null || tipo.isBlank()
                || precio == 0 || (!permiteExistenciaCero && existencia == 0)
                || requisitosHW == null || requisitosHW.isBlank() || requisitosSW == null || requisitosSW.isBlank()
                || descripcion == null || descripcion.isBlank() || imagen == null || imagen.isBlank()
                || bajaLogica < 0 || bajaLogica > 1) {
            throw new Exception("Articulo: faltan datos o tienen valores no válidos");
        }
    }

    private Vector<Vector<Object>> consultar(String query, Object... parametros) throws Exception {
        oAD = new AccesoDatos();
        try {
            oAD.conectar();
            return oAD.ejecutarConsultaPreparada(query, parametros);
        } finally {
            oAD.desconectar();
            oAD = null;
        }
    }

    private int ejecutar(String query, Object... parametros) throws Exception {
        oAD = new AccesoDatos();
        try {
            oAD.conectar();
            return oAD.ejecutarComandoPreparado(query, parametros);
        } finally {
            oAD.desconectar();
            oAD = null;
        }
    }

    public boolean isDisponible() {
        return fechaSalida != null && fechaSalida.before(new Date()) && existencia > 0;
    }

    public boolean isPublicado() {
        return fechaSalida != null && fechaSalida.before(new Date());
    }

    private String msg = "Apartar";
    private String idChck;

    public String getMsg() {
        if (isDisponible()) {
            msg = "Agregar al carrito";
        }
        return msg;
    }

    public String getChk() {
        idChck = isDisponible() ? "cbCantidad" : "cbApartado";
        return idChck;
    }
}