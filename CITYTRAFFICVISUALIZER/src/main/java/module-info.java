module com.example.citytrafficvisualizer {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.citytrafficvisualizer to javafx.fxml;
    exports com.example.citytrafficvisualizer;
}