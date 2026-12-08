package com.example.backend.db.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.example.backend.db.DB;
import com.example.backend.models.Komentar;

public class KomentarRepo implements IKomentarRepo {

    @Override
    public List<Komentar> getPoProizvodu(int proizvodId) {
        List<Komentar> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select k.*, ko.ime, ko.prezime from komentar k " +
                "join korisnik ko on k.klijent_id = ko.id " +
                "where k.proizvod_id = ? order by k.datum desc"
            );
        ) {
            stmt.setInt(1, proizvodId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Komentar k = new Komentar();
                k.setId(rs.getInt("id"));
                k.setProizvodId(rs.getInt("proizvod_id"));
                k.setKlijentId(rs.getInt("klijent_id"));
                k.setImeKlijenta(rs.getString("ime") + " " + rs.getString("prezime"));
                k.setTekst(rs.getString("tekst"));
                Timestamp ts = rs.getTimestamp("datum");
                k.setDatum(ts != null ? ts.toLocalDateTime() : null);
                lista.add(k);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public boolean dodaj(Komentar k) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into komentar (proizvod_id, klijent_id, tekst) values (?, ?, ?)"
            );
        ) {
            stmt.setInt(1, k.getProizvodId());
            stmt.setInt(2, k.getKlijentId());
            stmt.setString(3, k.getTekst());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean obrisi(int id) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("delete from komentar where id = ?");
        ) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}