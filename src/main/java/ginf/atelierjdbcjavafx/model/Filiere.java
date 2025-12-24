package ginf.atelierjdbcjavafx.model;

import javafx.beans.property.*;

public class Filiere {
    private final LongProperty id = new SimpleLongProperty(0);
    private final StringProperty code = new SimpleStringProperty();
    private final StringProperty nom = new SimpleStringProperty();
    private final StringProperty description = new SimpleStringProperty();
    private final IntegerProperty nbEleves = new SimpleIntegerProperty(0); // bonus

    public Filiere() {}
    public Filiere(long id, String code, String nom, String description) {
        setId(id); setCode(code); setNom(nom); setDescription(description);
    }

    public long getId() { return id.get(); }
    public void setId(long v) { id.set(v); }
    public LongProperty idProperty() { return id; }

    public String getCode() { return code.get(); }
    public void setCode(String v) { code.set(v); }
    public StringProperty codeProperty() { return code; }

    public String getNom() { return nom.get(); }
    public void setNom(String v) { nom.set(v); }
    public StringProperty nomProperty() { return nom; }

    public String getDescription() { return description.get(); }
    public void setDescription(String v) { description.set(v); }
    public StringProperty descriptionProperty() { return description; }

    public int getNbEleves() { return nbEleves.get(); }
    public void setNbEleves(int v) { nbEleves.set(v); }
    public IntegerProperty nbElevesProperty() { return nbEleves; }
}
