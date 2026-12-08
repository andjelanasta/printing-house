package com.example.backend.db.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.example.backend.db.DB;
import com.example.backend.models.Ponuda;
import com.example.backend.models.StavkaPonude;

public class PonudaRepo implements IPonudaRepo {

    @Override
    public boolean vecPoslataPonuda(int nabavkaId, int stamparijaId) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select count(*) as broj from ponuda where javna_nabavka_id = ? and stamparija_id = ?"
            );
        ) {
            stmt.setInt(1, nabavkaId);
            stmt.setInt(2, stamparijaId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("broj") > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public int posaljiPonudu(int nabavkaId, int stamparijaId, BigDecimal ukupnaCena) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into ponuda (javna_nabavka_id, stamparija_id, ukupna_cena) values (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
        ) {
            stmt.setInt(1, nabavkaId);
            stmt.setInt(2, stamparijaId);
            stmt.setBigDecimal(3, ukupnaCena);
            int redovaIzmenjeno = stmt.executeUpdate();
            if (redovaIzmenjeno > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public void dodajStavkuPonude(int ponudaId, int stavkaNabavkeId, BigDecimal cenaPoKomadu) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into stavka_ponude (ponuda_id, stavka_nabavke_id, cena_po_komadu) values (?, ?, ?)"
            );
        ) {
            stmt.setInt(1, ponudaId);
            stmt.setInt(2, stavkaNabavkeId);
            stmt.setBigDecimal(3, cenaPoKomadu);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Ponuda> getPoNabavci(int nabavkaId) {
        List<Ponuda> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select * from ponuda where javna_nabavka_id = ? order by ukupna_cena asc"
            );
        ) {
            stmt.setInt(1, nabavkaId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Ponuda p = new Ponuda();
                p.setId(rs.getInt("id"));
                p.setJavnaNabavkaId(rs.getInt("javna_nabavka_id"));
                p.setStamparijaId(rs.getInt("stamparija_id"));
                p.setUkupnaCena(rs.getBigDecimal("ukupna_cena"));
                lista.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public BigDecimal getMojaPonuda(int nabavkaId, int stamparijaId) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select ukupna_cena from ponuda where javna_nabavka_id = ? and stamparija_id = ?"
            );
        ) {
            stmt.setInt(1, nabavkaId);
            stmt.setInt(2, stamparijaId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getBigDecimal("ukupna_cena");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static BigDecimal getCenaZaStavku(int ponudaId, int stavkaNabavkeId) {
    try (
        Connection conn = DB.source().getConnection();
        PreparedStatement stmt = conn.prepareStatement(
            "select cena_po_komadu from stavka_ponude where ponuda_id = ? and stavka_nabavke_id = ?"
        );
    ) {
        stmt.setInt(1, ponudaId);
        stmt.setInt(2, stavkaNabavkeId);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) return rs.getBigDecimal("cena_po_komadu");
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return BigDecimal.ZERO;
}
}