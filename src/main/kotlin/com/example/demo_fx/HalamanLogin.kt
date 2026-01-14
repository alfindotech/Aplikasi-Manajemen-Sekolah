package com.example.demo_fx

import javafx.application.Application
import javafx.fxml.FXMLLoader
import javafx.scene.Scene
import javafx.stage.Stage

class HalamanLogin : Application() {

    override fun start(stage: Stage) {

        val fxml = javaClass.getResource("/com/example/demo_fx/HalamanLogin.fxml")
            ?: error("HalamanLogin.fxml tidak ditemukan")

        val css = javaClass.getResource("/com/example/demo_fx/style.css")
            ?: error("style.css tidak ditemukan")

        val loader = FXMLLoader(fxml)
        val scene = Scene(loader.load(), 350.0, 450.0)
        scene.stylesheets.add(css.toExternalForm())

        stage.scene = scene
        stage.title = "Login"
        stage.show()
    }
}

fun main() {
    DatabaseHelper.initDatabase()
    Application.launch(HalamanLogin::class.java)
}
