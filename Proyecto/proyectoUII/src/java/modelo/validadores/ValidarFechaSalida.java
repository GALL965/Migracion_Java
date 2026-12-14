package modelo.validadores;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

@FacesValidator("modelo.ValidarFechaSalida")
public class ValidarFechaSalida implements Validator<Object> {
    @Override
    public void validate(FacesContext arg0, UIComponent arg1, Object arg2)
            throws ValidatorException {
        if (!(arg2 instanceof java.util.Date)) {
            FacesMessage msj = new FacesMessage(FacesMessage.SEVERITY_ERROR, "fecha incorrecta", "La fecha no es correcta");
            throw new ValidatorException(msj);
        }
        String sFechaSalida = new java.text.SimpleDateFormat("yyyy-MM-dd").format((java.util.Date) arg2);
        Pattern p = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{2}");
        Matcher m = p.matcher(sFechaSalida);
        if (!m.matches()) {
            FacesMessage msj = new FacesMessage(FacesMessage.SEVERITY_ERROR, "fecha incorrecta", "La fecha no es correcta");
            throw new ValidatorException(msj);
        }
    }
}