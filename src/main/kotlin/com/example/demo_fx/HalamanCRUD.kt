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

class HalamanCRUD {

    @FXML lateinit var tableView: TableView<Student>
    @FXML lateinit var tfSearch: TextField

    @FXML lateinit var colNo: TableColumn<Student, Number>
    @FXML lateinit var colNama: TableColumn<Student, String>
    @FXML lateinit var colJenisKelamin: TableColumn<Student, String>
    @FXML lateinit var colNis: TableColumn<Student, String>
    @FXML lateinit var colKelas: TableColumn<Student, String>
    @FXML lateinit var colWaliKelas: TableColumn<Student, String>
    @FXML lateinit var colNoHp: TableColumn<Student, String>
    @FXML lateinit var colAlamat: TableColumn<Student, String>

    @FXML lateinit var tfNama: TextField
    @FXML lateinit var cbGender: ComboBox<String>
    @FXML lateinit var tfNis: TextField
    @FXML lateinit var cbKelas: ComboBox<String>
    @FXML lateinit var cbWaliKelas: ComboBox<String>
    @FXML lateinit var tfNoHp: TextField
    @FXML lateinit var tfAlamat: TextField

    private val studentDao = StudentDao()
    private val waliKelasDao = WaliKelasDao()
    private val kelasDao = KelasDao()
    private val masterData = FXCollections.observableArrayList<Student>()
    private lateinit var filteredData: FilteredList<Student>

    @FXML
    fun initialize() {
        // Setup gender ComboBox
        cbGender.items.addAll("Laki-Laki", "Perempuan")

        // Setup Wali Kelas ComboBox from wali_kelas table
        val waliList = waliKelasDao.getAll()
        cbWaliKelas.items = FXCollections.observableArrayList(
            waliList.map { it.nama }
        )

        // Setup Kelas ComboBox from kelas table
        val kelasList = kelasDao.getAll()
        cbKelas.items = FXCollections.observableArrayList(
            kelasList.map { "${it.kelas} - ${it.jurusan}" }
        )

        // Setup table columns with dynamic row numbers
        colNo.setCellValueFactory { 
            SimpleIntegerProperty(tableView.items.indexOf(it.value) + 1) 
        }

        colNama.cellValueFactory = PropertyValueFactory("nama")
        colJenisKelamin.cellValueFactory = PropertyValueFactory("jenisKelamin")
        colNis.cellValueFactory = PropertyValueFactory("nis")
        colKelas.cellValueFactory = PropertyValueFactory("kelas")
        colWaliKelas.cellValueFactory = PropertyValueFactory("waliKelas")
        colNoHp.cellValueFactory = PropertyValueFactory("noHp")
        colAlamat.cellValueFactory = PropertyValueFactory("alamat")

        filteredData = FilteredList(masterData) { true }
        tableView.items = filteredData

        tfSearch.textProperty().addListener { _, _, key ->
            val k = key.lowercase()
            filteredData.setPredicate {
                it.nama.lowercase().contains(k) ||
                        it.nis.lowercase().contains(k) ||
                        it.kelas.lowercase().contains(k)
            }
        }

        // Add listener to refresh table when data changes to update row numbers
        masterData.addListener { _: javafx.collections.ListChangeListener.Change<out Student> ->
            tableView.refresh()
        }

        loadData()

        FadeTransition(Duration.millis(600.0), tableView).apply {
            fromValue = 0.0
            toValue = 1.0
            play()
        }
    }

    private fun loadData() {
        masterData.setAll(studentDao.getAll())
        // Refresh Wali Kelas dropdown
        val waliList = waliKelasDao.getAll()
        cbWaliKelas.items = FXCollections.observableArrayList(waliList.map { it.nama })
        // Refresh Kelas dropdown
        val kelasList = kelasDao.getAll()
        cbKelas.items = FXCollections.observableArrayList(kelasList.map { "${it.kelas} - ${it.jurusan}" })
    }

    @FXML fun addStudent() {
        studentDao.insert(
            Student(
                nama = tfNama.text,
                jenisKelamin = cbGender.value ?: "",
                nis = tfNis.text,
                kelas = cbKelas.value ?: "",
                waliKelas = cbWaliKelas.value ?: "",
                noHp = tfNoHp.text,
                alamat = tfAlamat.text
            )
        )
        loadData()
        clearForm()
    }

    @FXML fun updateStudent() {
        val s = tableView.selectionModel.selectedItem ?: return
        s.nama = tfNama.text
        s.jenisKelamin = cbGender.value ?: ""
        s.nis = tfNis.text
        s.kelas = cbKelas.value ?: ""
        s.waliKelas = cbWaliKelas.value ?: ""
        s.noHp = tfNoHp.text
        s.alamat = tfAlamat.text
        studentDao.update(s)
        loadData()
    }

    @FXML fun deleteStudent() {
        val s = tableView.selectionModel.selectedItem ?: return
        studentDao.delete(s.id)
        loadData()
        clearForm()
    }

    private fun clearForm() {
        tfNama.clear()
        cbGender.value = null
        tfNis.clear()
        cbKelas.value = null
        cbWaliKelas.value = null
        tfNoHp.clear()
        tfAlamat.clear()
    }

    @FXML
    fun onTableRowClicked() {
        val selected = tableView.selectionModel.selectedItem
        if (selected != null) {
            tfNama.text = selected.nama
            cbGender.value = selected.jenisKelamin
            tfNis.text = selected.nis
            cbKelas.value = selected.kelas
            cbWaliKelas.value = selected.waliKelas
            tfNoHp.text = selected.noHp
            tfAlamat.text = selected.alamat
        }
    }

    @FXML
    fun exportExcel() {
        File("data_siswa.csv").printWriter().use {
            it.println("No,Nama,Jenis Kelamin,NIS,Kelas,Wali Kelas,No HP,Alamat")
            tableView.items.forEachIndexed { index, s ->
                it.println("${index + 1},${s.nama},${s.jenisKelamin},${s.nis},${s.kelas},${s.waliKelas},${s.noHp},${s.alamat}")
            }
        }
        Alert(Alert.AlertType.INFORMATION, "Export Excel berhasil").show()
    }

    @FXML
    fun exportPdf() {
        File("data_siswa.txt").printWriter().use {
            tableView.items.forEachIndexed { index, s ->
                it.println("${index + 1}. ${s.nama} | ${s.nis} | ${s.kelas} | ${s.waliKelas}")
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

