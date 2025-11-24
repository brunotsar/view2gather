module com.view2gather {
    requires transitive javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires javafx.graphics;
    
    opens com.view2gather to javafx.fxml;
    exports com.view2gather;
}
