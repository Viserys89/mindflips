@echo off
javac -encoding UTF-8 --module-path "C:/javafx-sdk-21.0.11/lib" --add-modules javafx.controls,javafx.fxml,javafx.media -cp "lib/mysql-connector-j-9.7.0.jar" -d bin src/mindflips/*.java
java --module-path "C:/javafx-sdk-21.0.11/lib" --add-modules javafx.controls,javafx.fxml,javafx.media -cp "bin;lib/mysql-connector-j-9.7.0.jar" mindflips.App