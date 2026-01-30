package com.rosan.spm;

import com.rosan.spm.dal.SpmDaoImpl;
import com.rosan.spm.dal.db.DbConfigLoader;
import com.rosan.spm.dal.db.DbConnection;
import com.rosan.spm.services.PropertyService;
import com.rosan.spm.util.DialogUtil;
import com.rosan.spm.util.Mapper;
import com.rosan.spm.view_models.HomeViewModel;
import com.rosan.spm.views.HomeView;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Properties;


/**
 * JavaFX App
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {

        try {
            Properties dbProps = DbConfigLoader.load();

            DbConnection connection = new DbConnection(
                    dbProps.getProperty("db.url"),
                    dbProps.getProperty("db.user"),
                    dbProps.getProperty("db.password")
            );

            // 🔥 TEST DB BEFORE ANYTHING ELSE
            connection.testConnection();

            SpmDaoImpl spmDao = new SpmDaoImpl(connection);
            Mapper mapper = new Mapper();

            PropertyService propertyService = new PropertyService(spmDao, mapper);

            HomeViewModel homeViewModel = new HomeViewModel(propertyService);
            HomeView homeView = new HomeView(homeViewModel);
            homeView.start(stage);

        } catch (SQLException ex) {

            DialogUtil.showFatalError(
                    "Error de conexión a la base de datos",
                    """
                    No se pudo conectar a MySQL.
        
                    Verifique:
                    • Que MySQL esté ejecutándose
                    • El puerto (3306)
                    • Usuario y contraseña
                    • El archivo spmdb.properties
        
                    Ubicación:
                    """ + DbConfigLoader.getConfigPath()
            );

            System.exit(1);

        } catch (Exception ex) {

            DialogUtil.showFatalError(
                    "Error inesperado",
                    ex.getMessage()
            );

            System.exit(1);
        }
    }

    public static void main(String[] args) {
        launch();
    }

}