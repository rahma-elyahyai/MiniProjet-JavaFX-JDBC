package ginf.atelierjdbcjavafx.dao;

import ginf.atelierjdbcjavafx.model.Cours;
import ginf.atelierjdbcjavafx.model.Eleve;

import java.sql.SQLException;
import java.util.List;

public interface EleveDAO {
    List<Eleve> findAll();
    List<Eleve> findAllJoinFiliere() throws SQLException; // JOIN obligatoire
    void insert(Eleve e) throws SQLException;
    void update(Eleve e) throws SQLException;
    void delete(long eleveId) throws SQLException;

    List<Cours> findCoursInscrits(long eleveId) throws SQLException;
    void inscrireCoursTransactionnel(long eleveId, List<Long> coursIds) throws SQLException;
}

