package com.example.demo_fx

class SettingsDao {

    fun get(): Settings {
        val sql = "SELECT * FROM settings LIMIT 1"

        DatabaseHelper.getConnection().use { conn ->
            val rs = conn.createStatement().executeQuery(sql)
            if (rs.next()) {
                return Settings(
                    rs.getInt("id"),
                    rs.getString("nama_sekolah"),
                    rs.getString("alamat"),
                    rs.getString("logo_path")
                )
            }
        }
        return Settings()
    }

    fun update(settings: Settings) {
        val sql = """
            UPDATE settings SET 
            nama_sekolah=?, alamat=?, logo_path=?
            WHERE id=?
        """
        DatabaseHelper.getConnection().use {
            val ps = it.prepareStatement(sql)
            ps.setString(1, settings.namaSekolah)
            ps.setString(2, settings.alamat)
            ps.setString(3, settings.logoPath)
            ps.setInt(4, settings.id)
            ps.executeUpdate()
        }
    }
}

