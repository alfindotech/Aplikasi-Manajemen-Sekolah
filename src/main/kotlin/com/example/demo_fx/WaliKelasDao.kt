package com.example.demo_fx

class WaliKelasDao {

    fun getAll(): List<WaliKelas> {
        val list = mutableListOf<WaliKelas>()
        val sql = "SELECT * FROM wali_kelas ORDER BY id ASC"

        DatabaseHelper.getConnection().use { conn ->
            conn.createStatement().use { st ->
                val rs = st.executeQuery(sql)
                while (rs.next()) {
                    list.add(
                        WaliKelas(
                            id = rs.getInt("id"),
                            nama = rs.getString("nama"),
                            jenisKelamin = rs.getString("jenis_kelamin"),
                            nis = rs.getString("nis"),
                            noHp = rs.getString("no_hp"),
                            alamat = rs.getString("alamat")
                        )
                    )
                }
            }
        }
        return list
    }

    fun insert(w: WaliKelas) {
        val sql = """
            INSERT INTO wali_kelas
            (nama, jenis_kelamin, nis, no_hp, alamat)
            VALUES (?, ?, ?, ?, ?)
        """.trimIndent()

        DatabaseHelper.getConnection().use { conn ->
            conn.prepareStatement(sql).use { ps ->
                ps.setString(1, w.nama)
                ps.setString(2, w.jenisKelamin)
                ps.setString(3, w.nis)
                ps.setString(4, w.noHp)
                ps.setString(5, w.alamat)
                ps.executeUpdate()
            }
        }
    }

    fun update(w: WaliKelas) {
        val sql = """
            UPDATE wali_kelas SET
            nama=?, jenis_kelamin=?, nis=?, no_hp=?, alamat=?
            WHERE id=?
        """.trimIndent()

        DatabaseHelper.getConnection().use { conn ->
            conn.prepareStatement(sql).use { ps ->
                ps.setString(1, w.nama)
                ps.setString(2, w.jenisKelamin)
                ps.setString(3, w.nis)
                ps.setString(4, w.noHp)
                ps.setString(5, w.alamat)
                ps.setInt(6, w.id)
                ps.executeUpdate()
            }
        }
    }

    fun delete(id: Int) {
        val sql = "DELETE FROM wali_kelas WHERE id=?"
        DatabaseHelper.getConnection().use { conn ->
            conn.prepareStatement(sql).use { ps ->
                ps.setInt(1, id)
                ps.executeUpdate()
            }
        }
    }
}

