package com.example.backend.db.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.example.backend.db.DB;
import com.example.backend.models.Kategorija;

public class KategorijaRepo implements IKategorijaRepo {

    @Override
    public List<Kategorija> getSve() {
        List<Kategorija> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("select * from kategorija order by naziv");
        ) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                lista.add(new Kategorija(rs.getInt("id"), rs.getString("naziv")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public boolean postoji(String naziv) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("select count(*) as broj from kategorija where naziv = ?");
        ) {
            stmt.setString(1, naziv);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("broj") > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean dodaj(Kategorija k) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("insert into kategorija (naziv) values (?)");
        ) {
            stmt.setString(1, k.getNaziv());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean izmeni(Kategorija k) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("update kategorija set naziv = ? where id = ?");
        ) {
            stmt.setString(1, k.getNaziv());
            stmt.setInt(2, k.getId());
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
            PreparedStatement stmt = conn.prepareStatement("delete from kategorija where id = ?");
        ) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}