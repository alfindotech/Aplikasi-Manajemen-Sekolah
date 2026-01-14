package com.example.demo_fx

import javafx.fxml.FXMLLoader
import javafx.scene.Scene
import javafx.stage.Stage

object Navigator {

    fun openLogin(stage: Stage) {
        val loader = FXMLLoader(
            Navigator::class.java.getResource(
                "/com/example/demo_fx/HalamanLogin.fxml"
            ) ?: error("HalamanLogin.fxml tidak ditemukan")
        )

        val scene = Scene(loader.load(), 350.0, 480.0)
        scene.stylesheets.add(
            Navigator::class.java.getResource(
                "/com/example/demo_fx/style.css"
            )!!.toExternalForm()
        )

        stage.scene = scene
        stage.title = "Login"
        stage.centerOnScreen()
    }

    fun openDashboard(stage: Stage) {
        val loader = FXMLLoader(
            Navigator::class.java.getResource(
                "/com/example/demo_fx/Dashboard.fxml"
            ) ?: error("Dashboard.fxml tidak ditemukan")
        )

        val scene = Scene(loader.load(), 1100.0, 650.0)
        scene.stylesheets.add(
            Navigator::class.java.getResource(
                "/com/example/demo_fx/style.css"
            )!!.toExternalForm()
        )

        stage.scene = scene
        stage.title = "Dashboard"
        stage.centerOnScreen()
    }

    fun openSettings(stage: Stage) {
        val loader = FXMLLoader(
            Navigator::class.java.getResource(
                "/com/example/demo_fx/HalamanSettings.fxml"
            ) ?: error("HalamanSettings.fxml tidak ditemukan")
        )

        val scene = Scene(loader.load(), 1000.0, 600.0)
        scene.stylesheets.add(
            Navigator::class.java.getResource(
                "/com/example/demo_fx/style.css"
            )!!.toExternalForm()
        )

        stage.scene = scene
        stage.title = "Pengaturan Aplikasi"
        stage.centerOnScreen()
    }

    fun openRegister(stage: Stage) {
        val loader = FXMLLoader(
            Navigator::class.java.getResource(
                "/com/example/demo_fx/HalamanRegister.fxml"
            ) ?: error("HalamanRegister.fxml tidak ditemukan")
        )

        val scene = Scene(loader.load(), 350.0, 500.0)
        scene.stylesheets.add(
            Navigator::class.java.getResource(
                "/com/example/demo_fx/style.css"
            )!!.toExternalForm()
        )

        stage.scene = scene
        stage.title = "Register"
        stage.centerOnScreen()
    }
}
