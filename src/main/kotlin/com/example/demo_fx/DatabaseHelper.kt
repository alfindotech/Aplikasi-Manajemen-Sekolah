package com.example.demo_fx

import java.sql.DriverManager

object DatabaseHelper {

    private const val DB_URL = "jdbc:sqlite:data_siswa.db"

    fun getConnection() = DriverManager.getConnection(DB_URL)

    fun initDatabase() {

        val student = """
            CREATE TABLE IF NOT EXISTS student (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT,
                jenis_kelamin TEXT,
                nis TEXT,
                kelas TEXT,
                wali_kelas TEXT,
                no_hp TEXT,
                alamat TEXT
            )
        """

        val wali = """
            CREATE TABLE IF NOT EXISTS wali_kelas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT,
                jenis_kelamin TEXT,
                nis TEXT,
                no_hp TEXT,
                alamat TEXT
            )
        """

        val kelas = """
            CREATE TABLE IF NOT EXISTS kelas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                kelas TEXT,
                jurusan TEXT
            )
        """

        val users = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE,
                password TEXT,
                role TEXT DEFAULT 'user'
            )
        """

        val settings = """
            CREATE TABLE IF NOT EXISTS settings (
                id INTEGER PRIMARY KEY,
                nama_sekolah TEXT DEFAULT '',
                alamat TEXT DEFAULT '',
                logo_path TEXT DEFAULT ''
            )
        """

        getConnection().use {
            it.createStatement().execute(student)
            it.createStatement().execute(wali)
            it.createStatement().execute(kelas)
            it.createStatement().execute(users)
            it.createStatement().execute(settings)

            // Create default admin user if not exists
            val rs = it.createStatement().executeQuery("SELECT COUNT(*) FROM users")
            if (rs.next() && rs.getInt(1) == 0) {
                it.createStatement().execute(
                    "INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin')"
                )
                it.createStatement().execute(
                    "INSERT INTO users (username, password, role) VALUES ('user', 'user123', 'user')"
                )
            }

            // Create default settings if not exists
            val rsSettings = it.createStatement().executeQuery("SELECT COUNT(*) FROM settings")
            if (rsSettings.next() && rsSettings.getInt(1) == 0) {
                it.createStatement().execute(
                    "INSERT INTO settings (id, nama_sekolah, alamat, logo_path) VALUES (1, 'SMKexample', 'Jl. Contoh No. 123', '')"
                )
            }
        }
    }
}
