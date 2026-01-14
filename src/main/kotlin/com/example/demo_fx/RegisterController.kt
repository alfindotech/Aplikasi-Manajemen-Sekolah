package com.example.demo_fx

import javafx.fxml.FXML
import javafx.fxml.FXMLLoader
import javafx.scene.Scene
import javafx.scene.control.Label
import javafx.scene.control.PasswordField
import javafx.scene.control.TextField
import javafx.stage.Stage

class RegisterController {

    @FXML lateinit var usernameField: TextField
    @FXML lateinit var passwordField: PasswordField
    @FXML lateinit var confirmPasswordField: PasswordField
    @FXML lateinit var messageLabel: Label

    @FXML
    fun register() {
        val username = usernameField.text.trim()
        val password = passwordField.text.trim()
        val confirm = confirmPasswordField.text.trim()

        if (username.isEmpty() || password.isEmpty()) {
            showError("Data tidak boleh kosong")
            return
        }

        if (password != confirm) {
            showError("Password tidak sama")
            return
        }

        val sql = "INSERT INTO users(username, password) VALUES(?, ?)"

        try {
            DatabaseHelper.getConnection().use { conn ->
                conn.prepareStatement(sql).use { ps ->
                    ps.setString(1, username)
                    ps.setString(2, password)
                    ps.executeUpdate()
                }
            }

            messageLabel.isVisible = true
            messageLabel.text = "Registrasi berhasil"
            backToLogin()

        } catch (e: Exception) {
            showError("Username sudah terdaftar")
        }
    }

    @FXML
    fun backToLogin() {
        val stage = usernameField.scene.window as Stage

        val loader = FXMLLoader(
            javaClass.getResource("HalamanLogin.fxml")
                ?: error("HalamanLogin.fxml tidak ditemukan")
        )

        val scene = Scene(loader.load(), 350.0, 480.0)
        scene.stylesheets.add(
            javaClass.getResource("style.css")!!.toExternalForm()
        )

        stage.scene = scene
        stage.title = "Halaman Login"
    }

    private fun showError(msg: String) {
        messageLabel.isVisible = true
        messageLabel.text = msg
    }
}
