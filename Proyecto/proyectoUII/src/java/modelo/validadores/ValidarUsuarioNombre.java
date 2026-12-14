package modelo.validadores;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

@FacesValidator("modelo.ValidarUsuarioNombre")
public class ValidarUsuarioNombre implements Validator<Object> {
    @Override
    public void validate(FacesContext arg0, UIComponent arg1, Object arg2)
            throws ValidatorException {
        String sNombre = arg2 == null ? "" : arg2.toString();
        Pattern p = Pattern.compile("[a-zA-Z0-9]{3,20}");
        Matcher m = p.matcher(sNombre);
        if (!m.matches()) {
            FacesMessage msj = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "nombre incorrecto",
                    "Formato de nombre incorrecto y sólo se permiten números y letras");
            throw new ValidatorException(msj);
        }
    }
}