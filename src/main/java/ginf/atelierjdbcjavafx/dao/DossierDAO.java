package ginf.atelierjdbcjavafx.dao;

import ginf.atelierjdbcjavafx.model.DossierAdministratif;

import java.util.List;

public interface DossierDAO {

    // CRUD + règles métier
    DossierAdministratif findByEleveId(long eleveId);

    List<DossierAdministratif> findAllWithEleve();

    boolean existsForEleve(long eleveId);

    void insert(DossierAdministratif d);

    void update(DossierAdministratif d);

    void delete(long id);

    // utilisé par DossierDialogController (create OR update)
    void saveOrUpdate(DossierAdministratif d);
}
