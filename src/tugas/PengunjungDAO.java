package tugas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PengunjungDAO {
    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, username, nama_lengkap FROM pengunjung "
                + "WHERE username = ? AND password = ?";
        try (Connection connection = Koneksi.getKoneksi();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, PasswordUtil.hash(password));
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Petugas(result.getInt("id"), result.getString("username"),
                            result.getString("nama_lengkap"), "pengunjung");
                }
            }
        }
        return null;
    }

    public void daftar(String username, String password, String namaLengkap) throws SQLException {
        String sql = "INSERT INTO pengunjung (username, password, nama_lengkap) VALUES (?, ?, ?)";
        try (Connection connection = Koneksi.getKoneksi();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, PasswordUtil.hash(password));
            statement.setString(3, namaLengkap);
            statement.executeUpdate();
        }
    }
}
