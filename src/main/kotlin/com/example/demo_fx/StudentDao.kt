package com.example.demo_fx

class StudentDao {

    fun getAll(): List<Student> {
        val list = mutableListOf<Student>()
        val sql = "SELECT * FROM student"

        DatabaseHelper.getConnection().use { conn ->
            val rs = conn.createStatement().executeQuery(sql)
            while (rs.next()) {
                list.add(
                    Student(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("jenis_kelamin"),
                        rs.getString("nis"),
                        rs.getString("kelas"),
                        rs.getString("wali_kelas"),
                        rs.getString("no_hp"),
                        rs.getString("alamat")
                    )
                )
            }
        }
        return list
    }

    fun insert(s: Student) {
        val sql = """
            INSERT INTO student (nama, jenis_kelamin, nis, kelas, wali_kelas, no_hp, alamat)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """
        DatabaseHelper.getConnection().use {
            val ps = it.prepareStatement(sql)
            ps.setString(1, s.nama)
            ps.setString(2, s.jenisKelamin)
            ps.setString(3, s.nis)
            ps.setString(4, s.kelas)
            ps.setString(5, s.waliKelas)
            ps.setString(6, s.noHp)
            ps.setString(7, s.alamat)
            ps.executeUpdate()
        }
    }

    fun update(s: Student) {
        val sql = """
            UPDATE student SET 
            nama=?, jenis_kelamin=?, nis=?, kelas=?, wali_kelas=?, no_hp=?, alamat=?
            WHERE id=?
        """
        DatabaseHelper.getConnection().use {
            val ps = it.prepareStatement(sql)
            ps.setString(1, s.nama)
            ps.setString(2, s.jenisKelamin)
            ps.setString(3, s.nis)
            ps.setString(4, s.kelas)
            ps.setString(5, s.waliKelas)
            ps.setString(6, s.noHp)
            ps.setString(7, s.alamat)
            ps.setInt(8, s.id)
            ps.executeUpdate()
        }
    }

    fun delete(id: Int) {
        DatabaseHelper.getConnection().use {
            it.createStatement().execute("DELETE FROM student WHERE id=$id")
        }
    }
}
