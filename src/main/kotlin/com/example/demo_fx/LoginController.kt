package com.example.demo_fx

import javafx.beans.property.BooleanProperty
import javafx.beans.property.SimpleBooleanProperty
import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.Scene
import javafx.scene.control.Alert
import javafx.scene.control.Button
import javafx.scene.control.CheckBox
import javafx.scene.control.Label
import javafx.scene.control.PasswordField
import javafx.scene.control.TextField
import javafx.scene.image.Image
import javafx.scene.image.ImageView
import javafx.scene.layout.AnchorPane
import javafx.scene.layout.StackPane
import javafx.stage.Stage
import java.util.prefs.Preferences

class LoginController {

    @FXML lateinit var usernameField: TextField
    @FXML lateinit var passwordField: PasswordField
    @FXML lateinit var messageLabel: Label
    @FXML lateinit var rememberMeCheckBox: CheckBox
    @FXML lateinit var togglePasswordButton: Button
    @FXML lateinit var eyeIcon: ImageView

    private val userDao = UserDao()
    private val prefs = Preferences.userRoot().node("AplikasiCRUD")
    private val passwordVisible = SimpleBooleanProperty(false)
    private var originalPasswordText = ""
    private var visiblePasswordField: TextField? = null

    private val eyeImage = Image(javaClass.getResourceAsStream("/com/example/demo_fx/icon/eye.png"))
    private val eyeSlashImage = Image(javaClass.getResourceAsStream("/com/example/demo_fx/icon/eye-off.png"))

    @FXML
    fun initialize() {
        // Load saved credentials if "remember me" was checked previously
        val savedUsername = prefs.get("remember_username", null)
        val savedPassword = prefs.get("remember_password", null)
        val rememberMe = prefs.getBoolean("remember_me", false)

        if (rememberMe && savedUsername != null && savedPassword != null) {
            usernameField.text = savedUsername
            passwordField.text = savedPassword
            rememberMeCheckBox.isSelected = true
        }
    }

    @FXML
    fun togglePassword() {
        passwordVisible.value = !passwordVisible.value
        updatePasswordVisibility(passwordVisible.value)
    }

    private fun updatePasswordVisibility(visible: Boolean) {
        // Get the StackPane containing PasswordField
        val stackPane = passwordField.parent as? StackPane
        
        if (stackPane != null) {
            if (visible) {
                // Show password - replace PasswordField with TextField
                if (passwordField.text.isNotEmpty()) {
                    originalPasswordText = passwordField.text
                }
                
                if (visiblePasswordField == null) {
                    visiblePasswordField = TextField(originalPasswordText)
                    visiblePasswordField!!.id = "visiblePasswordField"
                    visiblePasswordField!!.styleClass.add("input-field-with-eye")
                    visiblePasswordField!!.prefHeight = passwordField.prefHeight
                    visiblePasswordField!!.prefWidth = passwordField.prefWidth
                    
                    // Sync text changes back to password field
                    visiblePasswordField!!.textProperty().addListener { _, _, newValue ->
                        passwordField.text = newValue
                        originalPasswordText = newValue
                    }
                    
                    // Add TextField first (button will be on top due to StackPane)
                    stackPane.children.add(0, visiblePasswordField)
                } else {
                    visiblePasswordField!!.text = originalPasswordText
                    visiblePasswordField!!.isVisible = true
                }
                
                // Hide password field but keep it in scene
                passwordField.isVisible = false
                
                // Change icon to eye-slash (closed eye)
                eyeIcon.image = eyeSlashImage
            } else {
                // Hide password - show PasswordField again
                if (visiblePasswordField != null) {
                    visiblePasswordField!!.isVisible = false
                    passwordField.text = visiblePasswordField!!.text
                    originalPasswordText = visiblePasswordField!!.text
                }
                passwordField.isVisible = true
                
                // Change icon back to eye (open eye)
                eyeIcon.image = eyeImage
            }
        }
    }

    @FXML
    fun login() {
        val username = usernameField.text
        val password = passwordField.text

        if (username.isBlank() || password.isBlank()) {
            showAlert(Alert.AlertType.WARNING, "Peringatan", "Username dan Password tidak boleh kosong")
            return
        }

        // Handle remember me functionality
        if (rememberMeCheckBox.isSelected) {
            prefs.put("remember_username", username)
            prefs.put("remember_password", password)
            prefs.putBoolean("remember_me", true)
        } else {
            prefs.remove("remember_username")
            prefs.remove("remember_password")
            prefs.putBoolean("remember_me", false)
        }

        // Check credentials against users table
        val users = userDao.getAll()
        val validUser = users.find { it.username == username && it.password == password }

        if (validUser != null) {
            // Set current user for role-based access control
            DashboardController.currentUser = validUser
            
            val stage = usernameField.scene.window as Stage

            val loader = FXMLLoader(
                javaClass.getResource("/com/example/demo_fx/Dashboard.fxml")
                    ?: error("Dashboard.fxml tidak ditemukan")
            )

            // Make dashboard responsive with flexible initial size
            val scene = Scene(loader.load(), 1000.0, 600.0)
            scene.stylesheets.add(
                javaClass.getResource("/com/example/demo_fx/style.css")!!.toExternalForm()
            )

            stage.scene = scene
            stage.isResizable = true
            stage.title = "Dashboard - ${validUser.role.uppercase()}"
            
            // Maximize on smaller screens (mobile-like)
            val screenBounds = javafx.stage.Screen.getPrimary().visualBounds
            if (screenBounds.width < 1024 || screenBounds.height < 768) {
                stage.isMaximized = true
            }

            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Login berhasil sebagai ${validUser.role}")
        } else {
            showAlert(Alert.AlertType.ERROR, "Error", "Username atau Password salah")
        }
    }

    private fun showAlert(type: Alert.AlertType, title: String, message: String) {
        Alert(type).apply {
            headerText = title
            contentText = message
        }.show()
    }
}

