package modelo;

import java.util.Vector;
import java.io.Serializable;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String clave;
    protected String psswd;
    
    transient AccesoDatos oAD = null;
    
    public void setClave(String clave) { this.clave = clave; }
    public String getClave() { return this.clave; }
    public void setPsswd(String psswd) { this.psswd = psswd; }
    public String getPsswd() { return this.psswd; }
    
    public boolean buscarCvePwd()throws Exception {
        boolean bRet = false;
        Vector<Vector<Object>> rst = null;
        String sQuery = "";
        
        if (this.clave == null || this.clave.equals("") ||
            this.psswd == null || this.psswd.equals("")) {
            throw new Exception("Usuario.buscar: error de programación, falta indicar clave o contraseña");
	}
	else {
                sQuery = "select clave, psswd from usuario where clave = ? and psswd = ? and tipo = 0";
            
            /*Si oAD es nulo, tiene que crearlo y conectarlo, de otro modo
              supone que ya viene conectado*/
            oAD = new AccesoDatos();
            try {
                oAD.conectar();
                rst = oAD.ejecutarConsultaPreparada(sQuery, this.clave, this.psswd);
            } finally {
                oAD.desconectar();
                oAD = null;
            }
            if (rst != null && rst.size() == 1) {
                Vector<Object> vRowTemp = rst.elementAt(0);
		this.clave = (String) vRowTemp.elementAt(0);
                this.psswd = (String) vRowTemp.elementAt(1);
                bRet = true;
            }
	}
        return bRet;
    }
    
    public int insertar() throws Exception {
        int nRet = 0;
        String sQuery = "";
        
        if (this.clave == null || this.clave.equals("") ||
            this.psswd == null || this.psswd.equals("")) {
            throw new Exception("Usuario.insertar: error de programación, faltan datos");
	}
	else {
	    sQuery = "insert into usuario (clave, psswd, tipo) values (?, ?, 0)";
            oAD = new AccesoDatos();
            try {
                oAD.conectar();
                nRet = oAD.ejecutarComandoPreparado(sQuery, this.clave, this.psswd);
            } finally {
                oAD.desconectar();
                oAD = null;
            }
	}
        return nRet;
    }
}