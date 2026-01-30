package com.rosan.spm.views;

import com.rosan.spm.models.PropertyDisplayModel;
import com.rosan.spm.view_models.HomeViewModel;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.Objects;


public class HomeView implements BaseView{

    private final HomeViewModel viewModel;

    private Label lbTitle;
    private Button btAddProperty;
    private Button btEditProperty;
    private Button btDeleteProperty;
    private TableView<PropertyDisplayModel> tvProperty;
    private TableColumn<PropertyDisplayModel,String> tcPropertyName;
    private TableColumn<PropertyDisplayModel,String> tcPropertyLease;
    private TableColumn<PropertyDisplayModel,String> tcTenantName;
    private TableColumn<PropertyDisplayModel,String> tcTenantPhone;
    private TableColumn<PropertyDisplayModel,String> tcLeaseStatus;
    private TableColumn<PropertyDisplayModel,Integer> tcPendingPayments;

    public HomeView(HomeViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void start(Stage stage) {
        initComponents(stage);
        Scene scene = new Scene(createContent(),1200,800);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/styles/homeStyles.css")).toExternalForm());
        bindComponents(stage);
        stage.setScene(scene);
        stage.setTitle("SAKURAI");
        stage.show();
    }

    private void initComponents(Stage stage){
        lbTitle = new Label("Lista de Propiedades");
        lbTitle.getStyleClass().add("title");

        btAddProperty = new Button("Agregar Propiedad");
        btAddProperty.getStyleClass().addAll("add");

        btEditProperty = new Button("Editar Propiedad");
        btEditProperty.getStyleClass().addAll("edit");
        btEditProperty.setDisable(true);

        btDeleteProperty = new Button("Eliminar Propiedad");
        btDeleteProperty.getStyleClass().addAll("delete");
        btDeleteProperty.setDisable(true);

        tvProperty = new TableView<>();

        tcPropertyName = new TableColumn<>("Propiedad");
        tcPropertyName.setCellValueFactory(new PropertyValueFactory<>("propertyName"));
        tcPropertyName.setSortable(false);

        tcPropertyLease = new TableColumn<>("Alquiler");
        tcPropertyLease.setCellValueFactory(new PropertyValueFactory<>("propertyLease"));
        tcPropertyLease.setSortable(false);

        tcTenantName = new TableColumn<>("Nombre del inquilino");
        tcTenantName.setCellValueFactory(new PropertyValueFactory<>("tenantName"));
        tcTenantName.setSortable(false);

        tcTenantPhone = new TableColumn<>("Teléfono del inquilino");
        tcTenantPhone.setCellValueFactory(new PropertyValueFactory<>("tenantPhone"));
        tcTenantPhone.setSortable(false);

        tcPendingPayments = new TableColumn<>("# Pagos pendientes");
        tcPendingPayments.setCellValueFactory(new PropertyValueFactory<>("pendingPayments"));

        tcLeaseStatus = new TableColumn<>("Estado del alquiler");
        tcLeaseStatus.setCellValueFactory(new PropertyValueFactory<>("leaseStatus"));
        tcLeaseStatus.setSortable(false);

        tvProperty.setItems(viewModel.getProperties());

        tvProperty.setRowFactory(tv -> {
            TableRow<PropertyDisplayModel> row = new TableRow<>();

            row.itemProperty().addListener((obs, oldItem, newItem) -> {
                row.pseudoClassStateChanged(PseudoClass.getPseudoClass("green"), false);
                row.pseudoClassStateChanged(PseudoClass.getPseudoClass("yellow"), false);
                row.pseudoClassStateChanged(PseudoClass.getPseudoClass("red"), false);

                if (newItem != null) {
                    Integer pending = newItem.getPendingPayments();
                    if (pending == 0) {
                        row.pseudoClassStateChanged(PseudoClass.getPseudoClass("green"), true);
                    } else if (pending == 1) {
                        row.pseudoClassStateChanged(PseudoClass.getPseudoClass("yellow"), true);
                    } else if (pending > 1) {
                        row.pseudoClassStateChanged(PseudoClass.getPseudoClass("red"), true);
                    }
                }
            });

            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 2) {
                    viewModel.onDoubleClickItem(stage);
                }
            });

            return row;
        });


    }

    public void bindComponents(Stage stage){

        viewModel.selectedProperty().bind(tvProperty.getSelectionModel().selectedItemProperty());

        tvProperty.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean selected = newVal != null;
            btEditProperty.setDisable(!selected);
            btDeleteProperty.setDisable(!selected);
        });

        btAddProperty.setOnAction(actionEvent ->  viewModel.onAddPropertyClick(stage));

        btEditProperty.setOnAction(actionEvent -> viewModel.onEditPropertyClick(stage));

        btDeleteProperty.setOnAction(actionEvent -> viewModel.onDeletePropertyClick(stage));
    }

    private Region createContent(){
        BorderPane borderPane = new BorderPane();
        borderPane.setPadding(new Insets(30));
        borderPane.setTop(createTop());
        borderPane.setCenter(createCenter());

        return borderPane;
    }

    private Node createTop(){
        //first row
        HBox row1 = new HBox();
        row1.setAlignment(Pos.CENTER_LEFT);

        row1.getChildren().addAll(lbTitle);

        //second row
        HBox row2 = new HBox();
        row2.setAlignment(Pos.CENTER_LEFT);
        row2.setSpacing(10);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        row2.getChildren().addAll(btAddProperty,spacer,btEditProperty,btDeleteProperty);

        //component
        VBox topSection = new VBox(20);
        topSection.getChildren().addAll(row1,row2);

        return topSection;
    }

    private Node createCenter(){
        tvProperty.getColumns().add(tcPropertyName);
        tvProperty.getColumns().add(tcPropertyLease);
        tvProperty.getColumns().add(tcTenantName);
        tvProperty.getColumns().add(tcTenantPhone);
        tvProperty.getColumns().add(tcPendingPayments);
        tvProperty.getColumns().add(tcLeaseStatus);

        tvProperty.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        BorderPane.setMargin(tvProperty, new Insets(10, 0, 0, 0));

        return tvProperty;
    }

}
