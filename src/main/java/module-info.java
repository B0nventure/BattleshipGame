
module org.example.battleshipgame {
    requires javafx.controls;
    requires javafx.fxml;

    opens org.example.battleshipgame to javafx.fxml;
    exports org.example.battleshipgame;
}
