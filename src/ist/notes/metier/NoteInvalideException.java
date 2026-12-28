package ist.notes.metier;

/** Levée quand une règle de gestion est violée (note hors 0-20). */
public class NoteInvalideException extends Exception {
    private static final long serialVersionUID = 1L;

    public NoteInvalideException(String message) {
        super(message);
    }
}