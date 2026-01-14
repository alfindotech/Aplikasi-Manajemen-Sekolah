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

class HalamanKelas {

    @FXML lateinit var tableView: TableView<Kelas>
    @FXML lateinit var tfSearch: TextField
    @FXML lateinit var tfKelas: TextField
    @FXML lateinit var tfJurusan: TextField

    @FXML lateinit var colNo: TableColumn<Kelas, Number>
    @FXML lateinit var colKelas: TableColumn<Kelas, String>
    @FXML lateinit var colJurusan: TableColumn<Kelas, String>

    private val dao = KelasDao()
    private val masterData = FXCollections.observableArrayList<Kelas>()
    private lateinit var filteredData: FilteredList<Kelas>

    @FXML
    fun initialize() {
        colNo.setCellValueFactory {
            javafx.beans.property.SimpleIntegerProperty(
                tableView.items.indexOf(it.value) + 1
            )
        }

        colKelas.cellValueFactory = PropertyValueFactory("kelas")
        colJurusan.cellValueFactory = PropertyValueFactory("jurusan")

        filteredData = FilteredList(masterData) { true }
        tableView.items = filteredData

        tfSearch.textProperty().addListener { _, _, key ->
            val k = key.lowercase()
            filteredData.setPredicate {
                it.kelas.lowercase().contains(k) ||
                        it.jurusan.lowercase().contains(k)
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
        val kelas = Kelas(
            kelas = tfKelas.text,
            jurusan = tfJurusan.text
        )
        dao.insert(kelas)
        masterData.setAll(dao.getAll())
        clearFields()
        Alert(Alert.AlertType.INFORMATION, "Data berhasil ditambahkan").show()
    }

    @FXML
    fun update() {
        val selected = tableView.selectionModel.selectedItem ?: return
        selected.kelas = tfKelas.text
        selected.jurusan = tfJurusan.text
        dao.update(selected)
        masterData.setAll(dao.getAll())
        Alert(Alert.AlertType.INFORMATION, "Data berhasil diupdate").show()
    }

    @FXML
    fun delete() {
        val selected = tableView.selectionModel.selectedItem ?: return
        dao.delete(selected.id)
        masterData.setAll(dao.getAll())
        clearFields()
        Alert(Alert.AlertType.INFORMATION, "Data berhasil dihapus").show()
    }

    private fun clearFields() {
        tfKelas.text = ""
        tfJurusan.text = ""
    }

    @FXML
    fun onTableRowClicked() {
        val selected = tableView.selectionModel.selectedItem
        if (selected != null) {
            tfKelas.text = selected.kelas
            tfJurusan.text = selected.jurusan
        }
    }

    @FXML
    fun backToDashboard() {
        val stage = tableView.scene.window as Stage
        Navigator.openDashboard(stage)
    }
}

