package com.example.demo_fx

import javafx.animation.FadeTransition
import javafx.fxml.FXML
import javafx.scene.control.Alert
import javafx.scene.control.Button
import javafx.scene.control.Label
import javafx.scene.control.TextArea
import javafx.scene.control.TextField
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.stage.FileChooser
import javafx.stage.Stage
import javafx.util.Duration
import java.io.File

class HalamanSettings {

    @FXML lateinit var tfNamaSekolah: TextField
    @FXML lateinit var taAlamat: TextArea
    @FXML lateinit var imgLogo: ImageView
    @FXML lateinit var lblLogoPath: Label

    private val dao = SettingsDao()
    private var currentSettings = Settings()
    private var selectedLogoPath: String = ""

    @FXML
    fun initialize() {
        // Load settings from database
        currentSettings = dao.get()
        
        // Populate form fields
        tfNamaSekolah.text = currentSettings.namaSekolah
        taAlamat.text = currentSettings.alamat
        selectedLogoPath = currentSettings.logoPath
        
        // Update logo display
        updateLogoDisplay()

        // Add fade transition
        FadeTransition(Duration.millis(600.0), tfNamaSekolah).apply {
            fromValue = 0.0
            toValue = 1.0
            play()
        }
    }

    private fun updateLogoDisplay() {
        if (selectedLogoPath.isNotEmpty()) {
            try {
                val file = File(selectedLogoPath)
                if (file.exists()) {
                    imgLogo.image = Image(file.toURI().toString())
                    lblLogoPath.text = file.name
                } else {
                    loadDefaultLogo()
                }
            } catch (e: Exception) {
                loadDefaultLogo()
            }
        } else {
            loadDefaultLogo()
        }
    }

    private fun loadDefaultLogo() {
        imgLogo.image = Image(
            javaClass.getResource("/com/example/demo_fx/icon/siswa.png")?.toString() ?: ""
        )
        lblLogoPath.text = "Default Logo"
    }

    @FXML
    fun uploadLogo() {
        val fileChooser = FileChooser()
        fileChooser.title = "Pilih Logo Sekolah"
        fileChooser.extensionFilters.addAll(
            FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        )

        val stage = tfNamaSekolah.scene.window as Stage
        val file = fileChooser.showOpenDialog(stage)

        if (file != null) {
            selectedLogoPath = file.absolutePath
            updateLogoDisplay()
            Alert(Alert.AlertType.INFORMATION, "Logo berhasil dipilih").show()
        }
    }

    @FXML
    fun simpan() {
        currentSettings.namaSekolah = tfNamaSekolah.text
        currentSettings.alamat = taAlamat.text
        currentSettings.logoPath = selectedLogoPath

        dao.update(currentSettings)
        Alert(Alert.AlertType.INFORMATION, "Pengaturan berhasil disimpan").show()
    }

    @FXML
    fun pratinjau() {
        simpan()
        Alert(Alert.AlertType.INFORMATION, "Perubahan akan terlihat di Dashboard setelah kembali").show()
    }

    @FXML
    fun backToDashboard() {
        val stage = tfNamaSekolah.scene.window as Stage
        Navigator.openDashboard(stage)
    }
}
