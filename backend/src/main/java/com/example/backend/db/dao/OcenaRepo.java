package com.example.backend.db.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.example.backend.db.DB;

public class OcenaRepo implements IOcenaRepo {

    @Override
    public String getOcenaKlijenta(int proizvodId, int klijentId) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select tip from ocena_proizvoda where proizvod_id = ? and klijent_id = ?"
            );
        ) {
            stmt.setInt(1, proizvodId);
            stmt.setInt(2, klijentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getString("tip");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void postaviOcenu(int proizvodId, int klijentId, String tip) {
        // koristimo "upsert" - ako ocena vec postoji za tog klijenta/proizvod, samo je azuriramo
        // (npr. klijent je prvo lajkovao, pa predomislio se u dislajk)
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into ocena_proizvoda (proizvod_id, klijent_id, tip) values (?, ?, ?) " +
                "on duplicate key update tip = ?"
            );
        ) {
            stmt.setInt(1, proizvodId);
            stmt.setInt(2, klijentId);
            stmt.setString(3, tip);
            stmt.setString(4, tip);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void obrisiOcenu(int proizvodId, int klijentId) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "delete from ocena_proizvoda where proizvod_id = ? and klijent_id = ?"
            );
        ) {
            stmt.setInt(1, proizvodId);
            stmt.setInt(2, klijentId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}