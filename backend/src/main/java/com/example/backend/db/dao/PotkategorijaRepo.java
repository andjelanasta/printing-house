package com.example.backend.db.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.example.backend.db.DB;
import com.example.backend.models.Potkategorija;

public class PotkategorijaRepo implements IPotkategorijaRepo {

    @Override
    public List<Potkategorija> getSve() {
        List<Potkategorija> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select p.*, k.naziv as naziv_kategorije from potkategorija p " +
                "join kategorija k on p.kategorija_id = k.id order by k.naziv, p.naziv"
            );
        ) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public List<Potkategorija> getPoKategoriji(int kategorijaId) {
        List<Potkategorija> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select p.*, k.naziv as naziv_kategorije from potkategorija p " +
                "join kategorija k on p.kategorija_id = k.id where p.kategorija_id = ? order by p.naziv"
            );
        ) {
            stmt.setInt(1, kategorijaId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public boolean postoji(String naziv, int kategorijaId) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select count(*) as broj from potkategorija where naziv = ? and kategorija_id = ?"
            );
        ) {
            stmt.setString(1, naziv);
            stmt.setInt(2, kategorijaId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("broj") > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean dodaj(Potkategorija p) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into potkategorija (naziv, kategorija_id) values (?, ?)"
            );
        ) {
            stmt.setString(1, p.getNaziv());
            stmt.setInt(2, p.getKategorijaId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean izmeni(Potkategorija p) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "update potkategorija set naziv = ?, kategorija_id = ? where id = ?"
            );
        ) {
            stmt.setString(1, p.getNaziv());
            stmt.setInt(2, p.getKategorijaId());
            stmt.setInt(3, p.getId());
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
            PreparedStatement stmt = conn.prepareStatement("delete from potkategorija where id = ?");
        ) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Potkategorija mapRow(ResultSet rs) throws SQLException {
        Potkategorija p = new Potkategorija();
        p.setId(rs.getInt("id"));
        p.setNaziv(rs.getString("naziv"));
        p.setKategorijaId(rs.getInt("kategorija_id"));
        p.setNazivKategorije(rs.getString("naziv_kategorije"));
        return p;
    }
}