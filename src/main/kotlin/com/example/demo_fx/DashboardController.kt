package com.example.demo_fx

import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.Scene
import javafx.scene.control.Label
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.scene.layout.VBox
import javafx.stage.Stage
import java.io.File
import java.sql.Connection

class DashboardController {

    @FXML lateinit var lblSiswa: Label
    @FXML lateinit var lblWali: Label
    @FXML lateinit var lblKelas: Label
    @FXML lateinit var lblUser: Label
    @FXML lateinit var lblNamaSekolah: Label
    @FXML lateinit var lblAlamatSekolah: Label
    @FXML lateinit var imgLogoSekolah: ImageView
    @FXML lateinit var iconContainerUser: VBox
    @FXML lateinit var iconContainerSettings: VBox

    companion object {
        var currentUser: User? = null
    }

    @FXML
    fun initialize() {
        loadStatistics()
        loadSettings()
        applyRoleBasedVisibility()
    }

    private fun applyRoleBasedVisibility() {
        val isAdmin = currentUser?.role?.lowercase() == "admin"
        
        // Hide Data User and Settings for non-admin users
        iconContainerUser.isVisible = isAdmin
        iconContainerUser.isManaged = isAdmin
        iconContainerSettings.isVisible = isAdmin
        iconContainerSettings.isManaged = isAdmin
    }

    private fun loadStatistics() {
        DatabaseHelper.getConnection().use { conn ->
            lblSiswa.text = count(conn, "student").toString()
            lblWali.text = count(conn, "wali_kelas").toString()
            lblUser.text = count(conn, "users").toString()
            lblKelas.text = countDistinct(conn, "student", "kelas").toString()
        }
    }

    private fun loadSettings() {
        try {
            val settingsDao = SettingsDao()
            val settings = settingsDao.get()
            
            lblNamaSekolah.text = settings.namaSekolah.ifEmpty { "APLIKASI MANAJEMEN SEKOLAH" }
            lblAlamatSekolah.text = settings.alamat.ifEmpty { "Jl. Contoh No. 123" }
            
            // Load logo if exists
            if (settings.logoPath.isNotEmpty()) {
                try {
                    val file = File(settings.logoPath)
                    if (file.exists()) {
                        imgLogoSekolah.image = Image(file.toURI().toString())
                    }
                } catch (e: Exception) {
                    // Keep default logo
                }
            }
        } catch (e: Exception) {
            // Keep default values if settings loading fails
        }
    }

    private fun count(conn: Connection, table: String): Int {
        val rs = conn.createStatement()
            .executeQuery("SELECT COUNT(*) FROM $table")
        return rs.getInt(1)
    }

    private fun countDistinct(conn: Connection, table: String, column: String): Int {
        val rs = conn.createStatement()
            .executeQuery("SELECT COUNT(DISTINCT $column) FROM $table")
        return rs.getInt(1)
    }

    @FXML
    fun openDataSiswa() {
        openPage("HalamanCRUD.fxml", "Data Siswa")
    }

    @FXML
    fun iconDataSiswa() {
        openPage("HalamanCRUD.fxml", "Data Siswa")
    }

    @FXML
    fun iconDataWali() {
        openPage("HalamanWaliKelas.fxml", "Data Wali Kelas")
    }

    @FXML
    fun iconDataKelas() {
        openPage("HalamanKelas.fxml", "Data Kelas")
    }

    @FXML
    fun iconDataUser() {
        openPage("HalamanUser.fxml", "Data User")
    }

    @FXML
    fun iconSettings() {
        openPage("HalamanSettings.fxml", "Pengaturan", 1000.0, 600.0)
    }

    @FXML
    fun openWaliKelas() {
        openPage("HalamanWaliKelas.fxml", "Data Wali Kelas")
    }

    @FXML
    fun openDataKelas() {
        openPage("HalamanKelas.fxml", "Data Kelas")
    }

    @FXML
    fun openDataUser() {
        openPage("HalamanUser.fxml", "Data User")
    }

    @FXML
    fun kelolaSiswa() {
        openPage("HalamanCRUD.fxml", "Data Siswa")
    }

    @FXML
    fun kelolaWali() {
        openPage("HalamanWaliKelas.fxml", "Data Wali Kelas")
    }

    @FXML
    fun laporan() {
        // Placeholder for laporan functionality
        println("Laporan button clicked")
    }

    @FXML
    fun logout() {
        openPage("HalamanLogin.fxml", "Login", 350.0, 450.0)
    }

    private fun openPage(
        fxml: String,
        title: String,
        w: Double = 1100.0,
        h: Double = 650.0
    ) {
        val stage = lblSiswa.scene.window as Stage

        val loader = FXMLLoader(
            javaClass.getResource("/com/example/demo_fx/$fxml")
                ?: error("$fxml tidak ditemukan")
        )

        val scene = Scene(loader.load(), w, h)
        scene.stylesheets.add(
            javaClass.getResource("/com/example/demo_fx/style.css")!!.toExternalForm()
        )

        stage.scene = scene
        stage.title = title
    }
}
