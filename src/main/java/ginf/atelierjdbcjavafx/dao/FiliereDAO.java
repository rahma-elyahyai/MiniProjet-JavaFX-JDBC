package ginf.atelierjdbcjavafx.dao;


import ginf.atelierjdbcjavafx.model.Cours;
import ginf.atelierjdbcjavafx.model.Filiere;

import java.sql.SQLException;
import java.util.List;

public interface FiliereDAO {
    List<Filiere> findAllWithNbEleves() throws SQLException; // bonus + join
    void insert(Filiere f) throws SQLException;
    void update(Filiere f) throws SQLException;
    void delete(long filiereId) throws SQLException; // règle: interdit si contient élèves

    List<Cours> findCoursForFiliere(long filiereId) throws SQLException;
    void setCoursForFiliere(long filiereId, List<Long> coursIds) throws SQLException;
}
