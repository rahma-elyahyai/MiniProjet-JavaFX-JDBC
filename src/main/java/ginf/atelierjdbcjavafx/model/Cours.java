package ginf.atelierjdbcjavafx.model;

import javafx.beans.property.*;

public class Cours {
    private final LongProperty id = new SimpleLongProperty(0);
    private final StringProperty code = new SimpleStringProperty();
    private final StringProperty intitule = new SimpleStringProperty();

    public Cours() {}
    public Cours(long id, String code, String intitule) {
        setId(id); setCode(code); setIntitule(intitule);
    }

    public long getId() { return id.get(); }
    public void setId(long v) { id.set(v); }
    public LongProperty idProperty() { return id; }

    public String getCode() { return code.get(); }
    public void setCode(String v) { code.set(v); }
    public StringProperty codeProperty() { return code; }

    public String getIntitule() { return intitule.get(); }
    public void setIntitule(String v) { intitule.set(v); }
    public StringProperty intituleProperty() { return intitule; }
}
