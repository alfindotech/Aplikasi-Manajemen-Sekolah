package com.example.demo_fx

import javafx.animation.FadeTransition
import javafx.beans.property.SimpleIntegerProperty
import javafx.collections.FXCollections
import javafx.collections.transformation.FilteredList
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.scene.control.cell.PropertyValueFactory
import javafx.stage.Stage
import javafx.util.Duration
import java.io.File

class HalamanWaliKelas {

    @FXML lateinit var tableView: TableView<WaliKelas>
    @FXML lateinit var tfSearch: TextField
    @FXML lateinit var tfNama: TextField
    @FXML lateinit var cbGender: ComboBox<String>
    @FXML lateinit var tfNis: TextField
    @FXML lateinit var tfNoHp: TextField
    @FXML lateinit var tfAlamat: TextField

    @FXML lateinit var colNo: TableColumn<WaliKelas, Number>
    @FXML lateinit var colNama: TableColumn<WaliKelas, String>
    @FXML lateinit var colJenisKelamin: TableColumn<WaliKelas, String>
    @FXML lateinit var colNis: TableColumn<WaliKelas, String>
    @FXML lateinit var colNoHp: TableColumn<WaliKelas, String>
    @FXML lateinit var colAlamat: TableColumn<WaliKelas, String>

    private val dao = WaliKelasDao()
    private val masterData = FXCollections.observableArrayList<WaliKelas>()
    private lateinit var filteredData: FilteredList<WaliKelas>

    @FXML
    fun initialize() {
        // Setup ComboBox gender
        cbGender.items = FXCollections.observableArrayList("Laki-laki", "Perempuan")

        // Dynamic row numbers
        colNo.setCellValueFactory { 
            SimpleIntegerProperty(tableView.items.indexOf(it.value) + 1) 
        }

        colNama.cellValueFactory = PropertyValueFactory("nama")
        colJenisKelamin.cellValueFactory = PropertyValueFactory("jenisKelamin")
        colNis.cellValueFactory = PropertyValueFactory("nis")
        colNoHp.cellValueFactory = PropertyValueFactory("noHp")
        colAlamat.cellValueFactory = PropertyValueFactory("alamat")

        filteredData = FilteredList(masterData) { true }
        tableView.items = filteredData

        // Auto-refresh row numbers when data changes
        masterData.addListener { _: javafx.collections.ListChangeListener.Change<out WaliKelas> ->
            tableView.refresh()
        }

        tfSearch.textProperty().addListener { _, _, key ->
            val k = key.lowercase()
            filteredData.setPredicate {
                it.nama.lowercase().contains(k) ||
                        it.nis.lowercase().contains(k)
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
        val wali = WaliKelas(
            nama = tfNama.text,
            jenisKelamin = cbGender.value ?: "",
            nis = tfNis.text,
            noHp = tfNoHp.text,
            alamat = tfAlamat.text
        )
        dao.insert(wali)
        masterData.setAll(dao.getAll())
        clearFields()
        Alert(Alert.AlertType.INFORMATION, "Data berhasil ditambahkan").show()
    }

    @FXML
    fun update() {
        val selected = tableView.selectionModel.selectedItem ?: return
        selected.nama = tfNama.text
        selected.jenisKelamin = cbGender.value ?: ""
        selected.nis = tfNis.text
        selected.noHp = tfNoHp.text
        selected.alamat = tfAlamat.text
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
        tfNama.text = ""
        cbGender.value = null
        tfNis.text = ""
        tfNoHp.text = ""
        tfAlamat.text = ""
    }

    @FXML
    fun onTableRowClicked() {
        val selected = tableView.selectionModel.selectedItem
        if (selected != null) {
            tfNama.text = selected.nama
            cbGender.value = selected.jenisKelamin
            tfNis.text = selected.nis
            tfNoHp.text = selected.noHp
            tfAlamat.text = selected.alamat
        }
    }

    @FXML
    fun exportExcel() {
        File("wali_kelas.csv").printWriter().use {
            it.println("No,Nama,Jenis Kelamin,NIP,No HP,Alamat")
            tableView.items.forEachIndexed { index, w ->
                it.println("${index + 1},${w.nama},${w.jenisKelamin},${w.nis},${w.noHp},${w.alamat}")
            }
        }
        Alert(Alert.AlertType.INFORMATION, "Export Excel berhasil").show()
    }

    @FXML
    fun exportPdf() {
        File("wali_kelas.txt").printWriter().use {
            tableView.items.forEachIndexed { index, w ->
                it.println("${index + 1}. ${w.nama} | ${w.nis}")
            }
        }
        Alert(Alert.AlertType.INFORMATION, "Export TXT berhasil").show()
    }

    @FXML
    fun backToDashboard() {
        val stage = tableView.scene.window as Stage
        Navigator.openDashboard(stage)
    }
}

