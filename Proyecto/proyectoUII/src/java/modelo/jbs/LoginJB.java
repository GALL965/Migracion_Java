package modelo.jbs;

import modelo.Usuario;
import java.io.Serializable;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;
import modelo.Cliente;

@Named("oLogin")
@RequestScoped
public class LoginJB implements Serializable {
    private static final long serialVersionUID = 1L;
    @Inject
    private Identificado identificado;
    private String cve;
    private String pwd;

    public String getCve(){return cve;}
    public void setCve(String value){cve = value;}
    public String getPwd(){return pwd;}
    public void setPwd(String value){pwd = value;}

    public String login() {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        Usuario oUsu = new Cliente();
        String sRet = "index";
        oUsu.setClave(cve);
        oUsu.setPsswd(pwd);
        try {
            if(oUsu.buscarCvePwd()) {
                identificado.setUsuario(oUsu);
                guardarIdentidadEnSesion(facesContext);
            } else {
                oUsu = new Usuario();
                oUsu.setClave(cve);
                oUsu.setPsswd(pwd);
                if (oUsu.buscarCvePwd()){
                    identificado.setUsuario(oUsu);
                    guardarIdentidadEnSesion(facesContext);
                } else {
                    agregarError(facesContext, "Usuario o contraseña incorrectos.");
                    sRet = null;
                }
            }
        } catch(Exception e) {
            agregarError(facesContext, "No fue posible validar las credenciales.");
            sRet = null;
            e.printStackTrace();
        }
        return sRet;
    }

    private void agregarError(FacesContext facesContext, String mensaje) {
        if (facesContext != null) {
            facesContext.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, mensaje, null));
        }
    }

    private void guardarIdentidadEnSesion(FacesContext facesContext) {
        if (facesContext != null) {
            facesContext.getExternalContext().getSessionMap().put("oIdentificado", identificado);
        }
    }

    public String logout(){
        FacesContext facesContext = FacesContext.getCurrentInstance();
        HttpSession session =
        (HttpSession)facesContext.getExternalContext().
        getSession(false);
        if (session != null){
            session.invalidate();
        }
        return "index";
    }
}
