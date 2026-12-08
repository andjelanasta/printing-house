package com.example.backend.db.dao;

import java.sql.*;

import com.example.backend.db.DB;
import com.example.backend.models.PasswordResetToken;

public class PasswordResetRepo implements IPasswordResetRepo {

    @Override
    public void kreirajToken(int korisnikId, String token, java.time.LocalDateTime datumIsteka) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into password_reset_token (token, korisnik_id, datum_isteka, iskoriscen) values (?, ?, ?, false)"
            );
        ) {
            stmt.setString(1, token);
            stmt.setInt(2, korisnikId);
            stmt.setTimestamp(3, Timestamp.valueOf(datumIsteka));
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public PasswordResetToken getByToken(String token) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select * from password_reset_token where token = ?"
            );
        ) {
            stmt.setString(1, token);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                PasswordResetToken t = new PasswordResetToken();
                t.setId(rs.getInt("id"));
                t.setToken(rs.getString("token"));
                t.setKorisnikId(rs.getInt("korisnik_id"));
                t.setDatumIsteka(rs.getTimestamp("datum_isteka").toLocalDateTime());
                t.setIskoriscen(rs.getBoolean("iskoriscen"));
                return t;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void oznaciIskoriscenim(int tokenId) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "update password_reset_token set iskoriscen = true where id = ?"
            );
        ) {
            stmt.setInt(1, tokenId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}