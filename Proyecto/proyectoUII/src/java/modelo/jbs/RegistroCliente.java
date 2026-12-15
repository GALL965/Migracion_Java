package modelo.jbs;

import java.io.Serializable;
import java.util.regex.Pattern;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import modelo.Cliente;

@Named("oRegistroCliente")
@RequestScoped
public class RegistroCliente implements Serializable {
    private static final long serialVersionUID = 1L;
    private String clave;
    private String psswd;
    private String confirmarPsswd;
    private String nombreUsuario;
    private String apellidoP;
    private String apellidoM;
    private String telefonoF;
    private String telefonoC;
    private String correoE;

    public String registrar() {
        if (!esValido()) {
            return null;
        }

        Cliente cliente = new Cliente();
        cliente.setClave(clave.trim());
        cliente.setPsswd(psswd);
        cliente.setNombreUsuario(nombreUsuario.trim());
        cliente.setApellidoP(apellidoP.trim());
        cliente.setApellidoM(apellidoM.trim());
        cliente.setTelefonoF(telefonoF.trim());
        cliente.setTelefonoC(telefonoC == null ? "" : telefonoC.trim());
        cliente.setCorreoE(correoE.trim());

        try {
            if (cliente.insertar() != 1) {
                agregarError("No se pudo completar el registro.");
                return null;
            }
            return "clienteRegistrado?faces-redirect=true";
        } catch (Exception e) {
            agregarError("No se pudo completar el registro. Verifica que el nombre de cuenta no esté ocupado.");
            return null;
        }
    }

    private boolean esValido() {
        boolean valido = true;
        if (clave == null || !Pattern.matches("[A-Za-z]{3,20}", clave.trim())) {
            agregarError("El nombre de cuenta debe tener entre 3 y 20 letras.");
            valido = false;
        }
        if (psswd == null || !Pattern.matches("(?=.*[A-Za-z])(?=.*[0-9])[A-Za-z0-9]{6,12}", psswd)) {
            agregarError("La contraseña debe tener entre 6 y 12 caracteres e incluir letras y números.");
            valido = false;
        }
        if (psswd == null || !psswd.equals(confirmarPsswd)) {
            agregarError("Las contraseñas no coinciden.");
            valido = false;
        }
        if (!soloLetras(nombreUsuario) || !soloLetras(apellidoP) || !soloLetras(apellidoM)) {
            agregarError("Nombre y apellidos son obligatorios, de máximo 20 caracteres y deben contener solo letras.");
            valido = false;
        }
        if (telefonoF == null || !Pattern.matches("[0-9]{10}", telefonoF.trim())) {
            agregarError("El teléfono fijo debe contener diez dígitos.");
            valido = false;
        }
        if (telefonoC != null && !telefonoC.trim().isEmpty()
                && !Pattern.matches("[0-9]{10}", telefonoC.trim())) {
            agregarError("El teléfono celular debe contener diez dígitos.");
            valido = false;
        }
        if (correoE == null || correoE.trim().length() > 60
                || !Pattern.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+", correoE.trim())) {
            agregarError("Ingresa un correo electrónico válido de máximo 60 caracteres.");
            valido = false;
        }
        return valido;
    }

    private boolean soloLetras(String valor) {
        return valor != null && Pattern.matches("[A-Za-z]{1,20}", valor.trim());
    }

    protected void agregarError(String texto) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, texto, null));
        }
    }

    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getPsswd() { return psswd; }
    public void setPsswd(String psswd) { this.psswd = psswd; }
    public String getConfirmarPsswd() { return confirmarPsswd; }
    public void setConfirmarPsswd(String confirmarPsswd) { this.confirmarPsswd = confirmarPsswd; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getApellidoP() { return apellidoP; }
    public void setApellidoP(String apellidoP) { this.apellidoP = apellidoP; }
    public String getApellidoM() { return apellidoM; }
    public void setApellidoM(String apellidoM) { this.apellidoM = apellidoM; }
    public String getTelefonoF() { return telefonoF; }
    public void setTelefonoF(String telefonoF) { this.telefonoF = telefonoF; }
    public String getTelefonoC() { return telefonoC; }
    public void setTelefonoC(String telefonoC) { this.telefonoC = telefonoC; }
    public String getCorreoE() { return correoE; }
    public void setCorreoE(String correoE) { this.correoE = correoE; }
}