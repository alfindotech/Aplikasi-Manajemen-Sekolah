package com.example.demo_fx

class UserDao {

    fun getAll(): List<User> {
        val list = mutableListOf<User>()
        val sql = "SELECT * FROM users"

        DatabaseHelper.getConnection().use { conn ->
            val rs = conn.createStatement().executeQuery(sql)
            while (rs.next()) {
                list.add(
                    User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                    )
                )
            }
        }
        return list
    }

    fun insert(u: User) {
        val sql = """
            INSERT INTO users (username, password, role)
            VALUES (?, ?, ?)
        """
        DatabaseHelper.getConnection().use {
            val ps = it.prepareStatement(sql)
            ps.setString(1, u.username)
            ps.setString(2, u.password)
            ps.setString(3, u.role)
            ps.executeUpdate()
        }
    }

    fun update(u: User) {
        val sql = """
            UPDATE users SET 
            username=?, password=?, role=?
            WHERE id=?
        """
        DatabaseHelper.getConnection().use {
            val ps = it.prepareStatement(sql)
            ps.setString(1, u.username)
            ps.setString(2, u.password)
            ps.setString(3, u.role)
            ps.setInt(4, u.id)
            ps.executeUpdate()
        }
    }

    fun delete(id: Int) {
        DatabaseHelper.getConnection().use {
            it.createStatement().execute("DELETE FROM users WHERE id=$id")
        }
    }
}


