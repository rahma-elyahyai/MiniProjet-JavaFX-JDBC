package ginf.atelierjdbcjavafx.model;

import java.time.LocalDate;

public class DossierAdministratif {

    private long id;
    private long eleveId;
    private String numeroInscription;
    private LocalDate dateCreation;

    // ✅ pour l'affichage (join)
    private String eleveNom;
    private String elevePrenom;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getEleveId() { return eleveId; }
    public void setEleveId(long eleveId) { this.eleveId = eleveId; }

    public String getNumeroInscription() { return numeroInscription; }
    public void setNumeroInscription(String numeroInscription) { this.numeroInscription = numeroInscription; }

    public LocalDate getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDate dateCreation) { this.dateCreation = dateCreation; }

    public String getEleveNom() { return eleveNom; }
    public void setEleveNom(String eleveNom) { this.eleveNom = eleveNom; }

    public String getElevePrenom() { return elevePrenom; }
    public void setElevePrenom(String elevePrenom) { this.elevePrenom = elevePrenom; }
}
