package tn.esprit.autoloc.exception;

public class MultipleChoicesException extends RuntimeException {
    public MultipleChoicesException(String ressource, String attribut, Object valeur) {
        super("Plusieurs " + ressource + " trouvé(e)s avec " + attribut + " = " + valeur);
    }
}
