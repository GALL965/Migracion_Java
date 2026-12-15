package modelo;

import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Vector;

/**
 * Clase que realiza el acceso a la base de datos.
 * Driver, sUrl, sUsr, sPwd están fijos, pero deben leerse de un archivo encriptado
 * Autor: Beatriz A. Olivares Zepahua
 * Fecha: Enero 2004
 */
public final class AccesoDatos {

    private final String sUrl;
    private final String sUsr;
    private final String sPwd;
    private java.sql.Connection oConexion;
    
    public AccesoDatos() throws Exception {
        this(System.getProperty("tiendasw.jdbc.url"), System.getenv("TIENDASW_JDBC_URL"),
                System.getProperty("tiendasw.jdbc.user"), System.getenv("TIENDASW_JDBC_USER"),
                System.getProperty("tiendasw.jdbc.password"), System.getenv("TIENDASW_JDBC_PASSWORD"));
    }

    AccesoDatos(String urlProp, String urlEnv, String userProp, String userEnv, String pwdProp, String pwdEnv) {
        sUrl = resolverConfiguracion("tiendasw.jdbc.url", "TIENDASW_JDBC_URL", urlProp, urlEnv);
        sUsr = resolverConfiguracion("tiendasw.jdbc.user", "TIENDASW_JDBC_USER", userProp, userEnv);
        sPwd = resolverConfiguracion("tiendasw.jdbc.password", "TIENDASW_JDBC_PASSWORD", pwdProp, pwdEnv);
    }

    private String resolverConfiguracion(String propiedad, String variableEntorno, String valorProp, String valorEnv) {
        String valor = valorProp;
        if (valor == null || valor.isBlank()) {
            valor = valorEnv;
        }
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException("Falta configurar " + propiedad + " o " + variableEntorno);
        }
        return valor.trim();
    }

    /**
     * Realiza la conexión a la base de datos.
     */
    public void conectar() throws Exception {
        Class.forName("org.postgresql.Driver");
        oConexion = DriverManager.getConnection(sUrl, sUsr, sPwd);
    }

    /**
     * Realiza la desconexión a la base de datos.
     */
    public void desconectar() throws Exception {
		
        if (oConexion != null) {
            oConexion.close();
            oConexion = null;
        }
    }
        
    public synchronized Vector<Vector<Object>> ejecutarConsultaPreparada(String psQuery, Object... parametros)
            throws Exception {
        try (PreparedStatement stmt = oConexion.prepareStatement(psQuery)) {
            for (int i = 0; i < parametros.length; i++) {
                stmt.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rset = stmt.executeQuery()) {
                return convierteAVector(rset);
            }
        }
    }
         
    public synchronized int ejecutarComandoPreparado(String psStatement, Object... parametros)
            throws Exception {
        try {
            oConexion.setAutoCommit(false);
            try (PreparedStatement stmt = oConexion.prepareStatement(psStatement)) {
                for (int i = 0; i < parametros.length; i++) {
                    stmt.setObject(i + 1, parametros[i]);
                }
                int ret = stmt.executeUpdate();
                oConexion.commit();
                return ret;
            }
        } catch (SQLException e) {
            oConexion.rollback();
            throw e;
        } finally {
            oConexion.setAutoCommit(true);
        }
    }
        
    /**
     * Recorre un result set y entrega el vector resultante.
     */
    private synchronized Vector<Vector<Object>> convierteAVector(ResultSet rset) throws Exception {
        ResultSetMetaData rsmd = rset.getMetaData();
        int nNumCols = rsmd.getColumnCount();
        Vector<Vector<Object>> vrset = new Vector<>();
        while (rset.next()) {
            Vector<Object> vrsettmp = new Vector<>();
            for (int i = 1; i <= nNumCols; i++) {

                switch (rsmd.getColumnType(i)) {
                case Types.REAL:
                    vrsettmp.addElement(Float.valueOf(rset.getFloat(i)));
                    break;
                case Types.CHAR:
                case Types.VARCHAR:
                    vrsettmp.addElement(rset.getString(i));
                    break;
                case Types.INTEGER:
                    vrsettmp.addElement(Long.valueOf(rset.getLong(i)));
                    break;
                case Types.SMALLINT:
                    vrsettmp.addElement(Integer.valueOf(rset.getInt(i)));
                    break;
                case Types.BIGINT:
                case Types.NUMERIC:
                case Types.DECIMAL:
                case Types.DOUBLE:
                    vrsettmp.addElement(Double.valueOf(rset.getDouble(i)));
                    break;
                case Types.DATE:
                case Types.TIME:
                case Types.TIMESTAMP:
                    vrsettmp.addElement((rset.getTimestamp(i)==null?null:new Date(rset.getTimestamp(i).getTime())));
                    break;
               default:
                    String str = "" + rset.getString(i);
                    vrsettmp.addElement(str);
                } //switch  
            }  //for
            vrset.addElement(vrsettmp);
        } //while
        return vrset;
    }
        
    /**
     * Imprime en forma adecuada este objeto.
     * @return String los datos del objeto.
     */
    @Override
    public String toString() {
        return "AccesoDatos{connected=" + (oConexion != null) + "}";
    }
    
}