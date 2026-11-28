package com.pm.compiler.gui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CompilerApplication extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                CompilerApplication.class.getResource("compiler.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("TINY Compiler");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
