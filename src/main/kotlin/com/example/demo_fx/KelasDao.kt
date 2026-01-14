package com.example.demo_fx

class KelasDao {

    fun getAll(): List<Kelas> {
        val list = mutableListOf<Kelas>()
        val sql = "SELECT * FROM kelas"

        DatabaseHelper.getConnection().use { conn ->
            val rs = conn.createStatement().executeQuery(sql)
            while (rs.next()) {
                list.add(
                    Kelas(
                        rs.getInt("id"),
                        rs.getString("kelas"),
                        rs.getString("jurusan")
                    )
                )
            }
        }
        return list
    }

    fun insert(k: Kelas) {
        val sql = """
            INSERT INTO kelas (kelas, jurusan)
            VALUES (?, ?)
        """
        DatabaseHelper.getConnection().use {
            val ps = it.prepareStatement(sql)
            ps.setString(1, k.kelas)
            ps.setString(2, k.jurusan)
            ps.executeUpdate()
        }
    }

    fun update(k: Kelas) {
        val sql = """
            UPDATE kelas SET 
            kelas=?, jurusan=?
            WHERE id=?
        """
        DatabaseHelper.getConnection().use {
            val ps = it.prepareStatement(sql)
            ps.setString(1, k.kelas)
            ps.setString(2, k.jurusan)
            ps.setInt(3, k.id)
            ps.executeUpdate()
        }
    }

    fun delete(id: Int) {
        DatabaseHelper.getConnection().use {
            it.createStatement().execute("DELETE FROM kelas WHERE id=$id")
        }
    }
}

