package ginf.atelierjdbcjavafx.model;

import javafx.beans.property.*;

public class Eleve {
    private final LongProperty id = new SimpleLongProperty(0);
    private final StringProperty matricule = new SimpleStringProperty();
    private final StringProperty nom = new SimpleStringProperty();
    private final StringProperty prenom = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final ObjectProperty<StatutEleve> statut = new SimpleObjectProperty<>(StatutEleve.ACTIF);
    private final LongProperty filiereId = new SimpleLongProperty(0);
    private final StringProperty filiereCode = new SimpleStringProperty(); // join affichage
    private final StringProperty filiereNom = new SimpleStringProperty();  // join affichage

    public Eleve() {}

    public long getId() { return id.get(); }
    public void setId(long v) { id.set(v); }
    public LongProperty idProperty() { return id; }

    public String getMatricule() { return matricule.get(); }
    public void setMatricule(String v) { matricule.set(v); }
    public StringProperty matriculeProperty() { return matricule; }

    public String getNom() { return nom.get(); }
    public void setNom(String v) { nom.set(v); }
    public StringProperty nomProperty() { return nom; }

    public String getPrenom() { return prenom.get(); }
    public void setPrenom(String v) { prenom.set(v); }
    public StringProperty prenomProperty() { return prenom; }

    public String getEmail() { return email.get(); }
    public void setEmail(String v) { email.set(v); }
    public StringProperty emailProperty() { return email; }

    public StatutEleve getStatut() { return statut.get(); }
    public void setStatut(StatutEleve v) { statut.set(v); }
    public ObjectProperty<StatutEleve> statutProperty() { return statut; }

    public long getFiliereId() { return filiereId.get(); }
    public void setFiliereId(long v) { filiereId.set(v); }
    public LongProperty filiereIdProperty() { return filiereId; }

    public String getFiliereCode() { return filiereCode.get(); }
    public void setFiliereCode(String v) { filiereCode.set(v); }
    public StringProperty filiereCodeProperty() { return filiereCode; }

    public String getFiliereNom() { return filiereNom.get(); }
    public void setFiliereNom(String v) { filiereNom.set(v); }
    public StringProperty filiereNomProperty() { return filiereNom; }
}
