package ginf.atelierjdbcjavafx.dao;

import ginf.atelierjdbcjavafx.model.Cours;
import java.sql.SQLException;
import java.util.List;

public interface CoursDAO {
    List<Cours> findAll() throws SQLException;
    void insert(Cours c) throws SQLException;
    void update(Cours c) throws SQLException;
    void delete(long coursId) throws SQLException;
}

