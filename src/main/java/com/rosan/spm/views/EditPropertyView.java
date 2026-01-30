package com.rosan.spm.views;

import com.rosan.spm.view_models.EditPropertyViewModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.Objects;

public class EditPropertyView implements BaseView{

    private final EditPropertyViewModel viewModel;

    private Label lbTitle;

    private Label lbPropertyName;
    private TextField tfPropertyName;

    private Label lbTenantName;
    private TextField tfTenantName;

    private Label lbTenantPhone;
    private TextField tfTenantPhone;

    private Label lbStartDate;
    private DatePicker dpStartDate;

    private Label lbLeaseAmount;
    private TextField tfLeaseAmount;

    private Button btEditProperty;
    private Button btGoHome;

    public EditPropertyView(EditPropertyViewModel viewModel){
        this.viewModel = viewModel;
    }

    @Override
    public void start(Stage stage) {
        initComponents();
        Scene scene = new Scene(createContent(),600,800);
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/styles/addPropertyStyles.css")).toExternalForm());
        bindComponents(stage);
        stage.setScene(scene);
        stage.setTitle("SAKURAI");
        stage.show();
    }

    private void initComponents(){
        lbTitle = new Label("Editar Propiedad");
        lbTitle.getStyleClass().add("title");

        lbPropertyName = new Label("Nombre de la propiedad");
        tfPropertyName = new TextField();

        lbTenantName = new Label("Nombre del inquilino");
        tfTenantName = new TextField();

        lbTenantPhone = new Label("Teléfono del inquilino");
        tfTenantPhone = new TextField();

        lbStartDate = new Label("Fecha de arrendamiento");
        dpStartDate = new DatePicker();
        dpStartDate.setEditable(false);

        lbLeaseAmount = new Label("Monto del alquiler");
        tfLeaseAmount = new TextField();

        btEditProperty = new Button("Editar");
        btEditProperty.getStyleClass().add("primary-button");

        btGoHome = new Button("← Regresar");
        btGoHome.getStyleClass().add("back-button");
    }

    private void bindComponents(Stage stage){
        // Bidirectional bindings
        tfPropertyName.textProperty().bindBidirectional(viewModel.getEditPropertyModel().propertyName());

        tfTenantName.textProperty().bindBidirectional(viewModel.getEditPropertyModel().tenantName());

        tfTenantPhone.textProperty().bindBidirectional(viewModel.getEditPropertyModel().tenantPhone());

        dpStartDate.valueProperty().bindBidirectional(viewModel.getEditPropertyModel().startDate());

        // Lease amount handled separately (String ↔ Double)
        bindLeaseAmount();

        // Disable button until form valid
        btEditProperty.disableProperty().bind(viewModel.formValidProperty().not());

        btGoHome.setOnAction(actionEvent ->  viewModel.onGoHomeClick(stage));

        btEditProperty.setOnAction(actionEvent -> viewModel.onEditPropertyClick(stage));
    }

    //formatters
    private void bindLeaseAmount() {

        TextFormatter<String> formatter = new TextFormatter<>(change -> {
            String newText = change.getControlNewText();

            // Allow empty while typing
            if (newText.isEmpty()) {
                viewModel.getEditPropertyModel().setLeaseAmount(0.0);
                return change;
            }

            // Allow numbers and decimals
            if (newText.matches("\\d+(\\.\\d*)?")) {
                viewModel.getEditPropertyModel()
                        .setLeaseAmount(Double.parseDouble(newText));
                return change;
            }

            return null;
        });

        tfLeaseAmount.setTextFormatter(formatter);

        // 🔥 THIS LINE FIXES IT
        Double existingAmount = viewModel.getEditPropertyModel().getLeaseAmount();
        if (existingAmount != null && existingAmount > 0) {
            tfLeaseAmount.setText(existingAmount.toString());
        }
    }


    //components
    private Region createContent(){
        BorderPane borderPane = new BorderPane();
        borderPane.setPadding(new Insets(40));

        Node top = createTop();
        Node center = createCenter();

        BorderPane.setMargin(center, new Insets(30, 0, 30, 0)); // 👈 space below top

        borderPane.setTop(top);
        borderPane.setCenter(center);

        return borderPane;
    }

    private Node createTop(){
        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setSpacing(10);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        topBar.getChildren().addAll(
                lbTitle,
                spacer,
                btGoHome
        );

        return topBar;
    }

    private Node createCenter() {

        VBox form = new VBox(18);
        form.setFillWidth(true);

        form.getChildren().addAll(
                fieldBlock(lbPropertyName, tfPropertyName),
                fieldBlock(lbTenantName, tfTenantName),
                fieldBlock(lbTenantPhone, tfTenantPhone),
                fieldBlock(lbStartDate, dpStartDate),
                fieldBlock(lbLeaseAmount, tfLeaseAmount)
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        HBox actions = new HBox(btEditProperty);
        actions.setAlignment(Pos.CENTER_RIGHT);

        form.getChildren().addAll(spacer, actions);

        // Make inputs stretch
        tfPropertyName.setMaxWidth(Double.MAX_VALUE);
        tfTenantName.setMaxWidth(Double.MAX_VALUE);
        tfTenantPhone.setMaxWidth(Double.MAX_VALUE);
        tfLeaseAmount.setMaxWidth(Double.MAX_VALUE);
        dpStartDate.setMaxWidth(Double.MAX_VALUE);

        return form;
    }

    private VBox fieldBlock(Label label, Node field) {
        VBox box = new VBox(6);

        Label errorPlaceholder = new Label(" ");
        errorPlaceholder.getStyleClass().add("error-label");

        box.getChildren().addAll(label, field, errorPlaceholder);
        return box;
    }
}
