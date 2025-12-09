package ginf.atelierjdbcjavafx.dao;

import ginf.atelierjdbcjavafx.model.Formation;
import ginf.atelierjdbcjavafx.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FormationDAO {

    public List<Formation> getAll() throws SQLException {
        List<Formation> list = new ArrayList<>();
        String sql = "SELECT id, name FROM Formation";

        Connection cnx = DBConnection.getInstance().getConnection();
        try (Statement st = cnx.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Formation(
                        rs.getString("id"),
                        rs.getString("name")
                ));
            }
        }
        return list;
    }
}

