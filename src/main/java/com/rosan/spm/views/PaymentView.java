package com.rosan.spm.views;

import com.rosan.spm.models.PaymentRowModel;
import com.rosan.spm.models.SimplePropertyModel;
import com.rosan.spm.util.MoneyFormatter;
import com.rosan.spm.view_models.PaymentViewModel;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class PaymentView implements BaseView{

    private final PaymentViewModel viewModel;

    //header
    private Label lbTitle;
    private Button btGoHome;

    //top
    private Label lbPropertyName;
    private Label lbTenantName;
    private Label lbTenantPhone;
    private Label lbLeaseAmount;
    private Label lbStartDate;

    private TableView<PaymentRowModel> tvPayments;

    private TableColumn<PaymentRowModel, Number> tcYear;
    private TableColumn<PaymentRowModel, String> tcMonth;
    private TableColumn<PaymentRowModel, Number> tcDay;
    private TableColumn<PaymentRowModel, String> tcAmount;
    private TableColumn<PaymentRowModel, Boolean> tcPaid;

    private Button btAddMonth;

    public PaymentView(PaymentViewModel viewModel){
        this.viewModel = viewModel;
    }

    @Override
    public void start(Stage stage) {
        initComponents();
        Scene scene = new Scene(createContent(),1200,800);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/styles/paymentStyles.css")).toExternalForm());
        bindComponents(stage);
        stage.setScene(scene);
        stage.setTitle("SAKURAI");
        stage.show();
    }

    private void initComponents() {
        lbTitle = new Label("Lista de Pagos");
        lbTitle.getStyleClass().add("title");

        btGoHome = new Button("← Regresar");
        btGoHome.getStyleClass().add("back-button");

        lbPropertyName = new Label();
        lbLeaseAmount = new Label();
        lbStartDate = new Label();
        lbTenantName = new Label();
        lbTenantPhone = new Label();

        // Table
        tvPayments = new TableView<>();

        tcYear = new TableColumn<>("Año");
        tcMonth = new TableColumn<>("Mes");
        tcDay = new TableColumn<>("Dia");
        tcAmount = new TableColumn<>("Alquiler");
        tcPaid = new TableColumn<>("Pagado");

        btAddMonth = new Button("+ Agregar mes");
        btAddMonth.getStyleClass().add("add-month-button");
    }

    private void bindComponents(Stage stage){
        SimplePropertyModel property = viewModel.getProperty();

        lbPropertyName.textProperty().bind(
                Bindings.concat("Propiedad: ", property.getPropertyName())
        );

        lbTenantName.textProperty().bind(
                Bindings.concat("Inquilino: ", property.getTenantName())
        );

        lbTenantPhone.textProperty().bind(
                Bindings.concat("Teléfono: ", property.getTenantPhone())
        );

        lbLeaseAmount.textProperty().bind(
                Bindings.createStringBinding(
                        () -> "Monto Alquiler: " +
                                MoneyFormatter.rd(property.getLeaseAmount().get()),
                        property.getLeaseAmount()
                )
        );

        lbStartDate.textProperty().bind(
                property.getLeaseStartDate().asString("Arrendamiento: %1$td/%1$tm/%1$tY")
        );

        btGoHome.setOnAction(e -> viewModel.onGoHomeClick(stage));

        btAddMonth.setOnAction(e -> viewModel.onAddNextMonth());

        configureTable();
    }

    private void configureTable() {

        tcYear.setCellValueFactory(cell ->
                Bindings.createIntegerBinding(
                        () -> cell.getValue().getYearMonth().getYear()
                )
        );

        tcMonth.setCellValueFactory(cell ->
                Bindings.createStringBinding(() ->
                        cell.getValue()
                                .getYearMonth()
                                .getMonth()
                                .getDisplayName(
                                        java.time.format.TextStyle.FULL,
                                        new java.util.Locale("es", "ES")
                                )
                )
        );


        tcDay.setCellValueFactory(cell ->
                Bindings.createIntegerBinding(() -> {
                    var date = cell.getValue().paymentDateProperty().get();
                    return date != null ? date.getDayOfMonth() : null;
                })
        );

        tcAmount.setCellValueFactory(cell ->
                Bindings.createStringBinding(
                        () -> MoneyFormatter.rd(
                                cell.getValue().amountProperty().get()
                        ),
                        cell.getValue().amountProperty()
                )
        );

        // Checkbox cell
        tcPaid.setCellValueFactory(cell ->
                cell.getValue().paidProperty()
        );

        tcPaid.setCellFactory(CheckBoxTableCell.forTableColumn(tcPaid));
        tcPaid.setEditable(true);

        tvPayments.getColumns().addAll(
                tcYear,
                tcMonth,
                tcDay,
                tcAmount,
                tcPaid
        );

        tvPayments.setEditable(true);
        tvPayments.setItems(viewModel.getPayments());
        tvPayments.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    //components

    private Region createContent(){
        BorderPane borderPane = new BorderPane();
        borderPane.setPadding(new Insets(30));
        borderPane.setTop(createTop());
        borderPane.setCenter(createCenter());

        return borderPane;
    }

    private Node createTop(){
        // Header row (title + back)
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(lbTitle, spacer, btGoHome);

        // Lease info block
        VBox leaseInfo = new VBox(6);
        leaseInfo.setPadding(new Insets(20, 0, 0, 0));

        lbPropertyName.getStyleClass().add("info-label");
        lbTenantName.getStyleClass().add("info-label");
        lbTenantPhone.getStyleClass().add("info-label");
        lbLeaseAmount.getStyleClass().add("info-label");
        lbStartDate.getStyleClass().add("info-label");

        leaseInfo.getChildren().addAll(
                lbPropertyName,
                lbTenantName,
                lbTenantPhone,
                lbLeaseAmount,
                lbStartDate
        );

        VBox top = new VBox(10);
        top.getChildren().addAll(header, leaseInfo);

        return top;
    }

    private Node createCenter(){
        //tvPayments.setPrefHeight(600);
        HBox tableActions = new HBox();
        tableActions.setAlignment(Pos.CENTER_LEFT);
        tableActions.getChildren().add(btAddMonth);

        VBox container = new VBox(10);
        VBox.setVgrow(tvPayments, Priority.ALWAYS);

        container.getChildren().addAll(tableActions, tvPayments);

        BorderPane.setMargin(container, new Insets(20, 0, 0, 0));
        return container;
    }

}
