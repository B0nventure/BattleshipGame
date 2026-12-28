
package org.example.battleshipgame;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import org.example.battleshipgame.view.GameView;

/**
 * Main entry point for the Battleship application.
 */
public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {

        GameView gameView = new GameView();

        Scene scene = new Scene(
                gameView.getRoot(),
                650,
                700
        );

        stage.setTitle("Battleship Game");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
}
