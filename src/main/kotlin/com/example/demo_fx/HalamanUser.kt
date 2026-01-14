package com.example.demo_fx

import javafx.animation.FadeTransition
import javafx.collections.FXCollections
import javafx.collections.transformation.FilteredList
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.scene.control.cell.PropertyValueFactory
import javafx.stage.Stage
import javafx.util.Duration
import java.io.File

class HalamanUser {

    @FXML lateinit var tableView: TableView<User>
    @FXML lateinit var tfSearch: TextField
    @FXML lateinit var tfUsername: TextField
    @FXML lateinit var tfPassword: PasswordField
    @FXML lateinit var cbRole: ComboBox<String>

    @FXML lateinit var colNo: TableColumn<User, Number>
    @FXML lateinit var colUsername: TableColumn<User, String>
    @FXML lateinit var colPassword: TableColumn<User, String>
    @FXML lateinit var colRole: TableColumn<User, String>

    private val dao = UserDao()
    private val masterData = FXCollections.observableArrayList<User>()
    private lateinit var filteredData: FilteredList<User>

    @FXML
    fun initialize() {
        // Setup ComboBox role
        cbRole.items = FXCollections.observableArrayList("admin", "user")

        colNo.setCellValueFactory {
            javafx.beans.property.SimpleIntegerProperty(
                tableView.items.indexOf(it.value) + 1
            )
        }

        colUsername.cellValueFactory = PropertyValueFactory("username")
        colPassword.cellValueFactory = PropertyValueFactory("password")
        colRole.cellValueFactory = PropertyValueFactory("role")

        filteredData = FilteredList(masterData) { true }
        tableView.items = filteredData

        tfSearch.textProperty().addListener { _, _, key ->
            val k = key.lowercase()
            filteredData.setPredicate {
                it.username.lowercase().contains(k) ||
                        it.role.lowercase().contains(k)
            }
        }

        masterData.setAll(dao.getAll())

        FadeTransition(Duration.millis(600.0), tableView).apply {
            fromValue = 0.0
            toValue = 1.0
            play()
        }
    }

    @FXML
    fun add() {
        if (tfUsername.text.isBlank() || tfPassword.text.isBlank()) {
            Alert(Alert.AlertType.WARNING, "Username dan Password tidak boleh kosong").show()
            return
        }

        val user = User(
            username = tfUsername.text,
            password = tfPassword.text,
            role = cbRole.value ?: "user"
        )
        dao.insert(user)
        masterData.setAll(dao.getAll())
        clearFields()
        Alert(Alert.AlertType.INFORMATION, "User berhasil ditambahkan").show()
    }

    @FXML
    fun update() {
        val selected = tableView.selectionModel.selectedItem ?: return
        selected.username = tfUsername.text
        selected.password = tfPassword.text
        selected.role = cbRole.value ?: "user"
        dao.update(selected)
        masterData.setAll(dao.getAll())
        Alert(Alert.AlertType.INFORMATION, "User berhasil diupdate").show()
    }

    @FXML
    fun delete() {
        val selected = tableView.selectionModel.selectedItem ?: return
        dao.delete(selected.id)
        masterData.setAll(dao.getAll())
        clearFields()
        Alert(Alert.AlertType.INFORMATION, "User berhasil dihapus").show()
    }

    private fun clearFields() {
        tfUsername.text = ""
        tfPassword.text = ""
        cbRole.value = null
    }

    @FXML
    fun onTableRowClicked() {
        val selected = tableView.selectionModel.selectedItem
        if (selected != null) {
            tfUsername.text = selected.username
            tfPassword.text = selected.password
            cbRole.value = selected.role
        }
    }

    @FXML
    fun exportExcel() {
        File("users.csv").printWriter().use {
            it.println("Username,Password,Role")
            tableView.items.forEach { u ->
                it.println("${u.username},${u.password},${u.role}")
            }
        }
        Alert(Alert.AlertType.INFORMATION, "Export CSV berhasil").show()
    }

    @FXML
    fun backToDashboard() {
        val stage = tableView.scene.window as Stage
        Navigator.openDashboard(stage)
    }
}


