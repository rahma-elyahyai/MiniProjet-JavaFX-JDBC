package ginf.atelierjdbcjavafx.dao.impl;

import ginf.atelierjdbcjavafx.dao.DossierDAO;
import ginf.atelierjdbcjavafx.model.DossierAdministratif;
import ginf.atelierjdbcjavafx.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DossierDAOImpl implements DossierDAO {

    @Override
    public DossierAdministratif findByEleveId(long eleveId) {
        String sql = "SELECT * FROM dossier_administratif WHERE eleve_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, eleveId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                DossierAdministratif d = new DossierAdministratif();
                d.setId(rs.getLong("id"));
                d.setEleveId(eleveId);
                d.setNumeroInscription(rs.getString("numero_inscription"));
                d.setDateCreation(rs.getDate("date_creation").toLocalDate());
                return d;
            }
            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur chargement dossier administratif", e);
        }
    }

    @Override
    public void saveOrUpdate(DossierAdministratif d) {
        if (d.getId() == 0) insert(d);
        else update(d);
    }

    // ✅ LISTE des dossiers + infos élève (JOIN)

    public List<DossierAdministratif> findAllWithEleve() {
        String sql = """
                SELECT d.id, d.eleve_id, d.numero_inscription, d.date_creation,
                       e.nom AS eleve_nom, e.prenom AS eleve_prenom
                FROM dossier_administratif d
                JOIN eleve e ON e.id = d.eleve_id
                ORDER BY d.id DESC
                """;

        List<DossierAdministratif> list = new ArrayList<>();

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                DossierAdministratif d = new DossierAdministratif();
                d.setId(rs.getLong("id"));
                d.setEleveId(rs.getLong("eleve_id"));
                d.setNumeroInscription(rs.getString("numero_inscription"));
                d.setDateCreation(rs.getDate("date_creation").toLocalDate());

                // ⚠️ nécessite eleveNom / elevePrenom dans le model
                d.setEleveNom(rs.getString("eleve_nom"));
                d.setElevePrenom(rs.getString("eleve_prenom"));

                list.add(d);
            }

            return list;

        } catch (SQLException e) {
            throw new RuntimeException("Erreur liste dossiers", e);
        }
    }

    // ✅ règle 1–1

    public boolean existsForEleve(long eleveId) {
        String sql = "SELECT 1 FROM dossier_administratif WHERE eleve_id=? LIMIT 1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, eleveId);
            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur vérification dossier élève", e);
        }
    }


    public void insert(DossierAdministratif d) {
        String sql = "INSERT INTO dossier_administratif(eleve_id, numero_inscription, date_creation) VALUES (?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, d.getEleveId());
            ps.setString(2, d.getNumeroInscription());
            ps.setDate(3, Date.valueOf(d.getDateCreation()));
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) d.setId(keys.getLong(1));

        } catch (SQLException e) {
            throw new RuntimeException("Erreur insertion dossier", e);
        }
    }

    public void update(DossierAdministratif d) {
        String sql = "UPDATE dossier_administratif SET eleve_id=?, numero_inscription=?, date_creation=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, d.getEleveId());
            ps.setString(2, d.getNumeroInscription());
            ps.setDate(3, Date.valueOf(d.getDateCreation()));
            ps.setLong(4, d.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur modification dossier", e);
        }
    }


    public void delete(long id) {
        String sql = "DELETE FROM dossier_administratif WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erreur suppression dossier", e);
        }
    }
}
