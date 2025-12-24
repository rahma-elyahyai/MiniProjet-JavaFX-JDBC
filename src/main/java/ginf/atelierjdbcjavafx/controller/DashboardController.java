package ginf.atelierjdbcjavafx.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import ginf.atelierjdbcjavafx.dao.FiliereDAO;
import ginf.atelierjdbcjavafx.dao.impl.FiliereDAOImpl;
import ginf.atelierjdbcjavafx.model.Filiere;
import ginf.atelierjdbcjavafx.util.FxAlert;

public class DashboardController {

    @FXML private TableView<Filiere> tableFilieres;
    @FXML private TableColumn<Filiere, String> colCode;
    @FXML private TableColumn<Filiere, String> colNom;
    @FXML private TableColumn<Filiere, Integer> colNb;
    @FXML private TableColumn<Filiere, String> colDesc;

    private final FiliereDAO filiereDAO = new FiliereDAOImpl();

    @FXML
    private void initialize() {
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colNb.setCellValueFactory(new PropertyValueFactory<>("nbEleves"));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        refresh();
    }

    @FXML
    public void refresh() {
        try {
            tableFilieres.setItems(FXCollections.observableArrayList(filiereDAO.findAllWithNbEleves()));
        } catch (Exception e) {
            FxAlert.error("Dashboard", e.getMessage());
        }
    }
}

