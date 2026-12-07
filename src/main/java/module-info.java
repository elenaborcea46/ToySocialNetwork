module toysocialnetwork{
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    exports application;

    opens domain to javafx.base;
    opens controller to javafx.fxml;
}