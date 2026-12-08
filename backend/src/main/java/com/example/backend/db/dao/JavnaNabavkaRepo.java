package com.example.backend.db.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.example.backend.db.DB;
import com.example.backend.models.JavnaNabavka;
import com.example.backend.models.StavkaNabavke;

public class JavnaNabavkaRepo implements IJavnaNabavkaRepo {

    @Override
    public int kreiraj(JavnaNabavka nabavka) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into javna_nabavka (klijent_id, datum_zatvaranja, status) values (?, ?, 'OTVORENA')",
                Statement.RETURN_GENERATED_KEYS
            );
        ) {
            stmt.setInt(1, nabavka.getKlijentId());
            stmt.setTimestamp(2, Timestamp.valueOf(nabavka.getDatumZatvaranja()));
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
    public void dodajStavku(int nabavkaId, String nazivProizvoda, int kolicina) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into stavka_nabavke (javna_nabavka_id, naziv_proizvoda, kolicina) values (?, ?, ?)"
            );
        ) {
            stmt.setInt(1, nabavkaId);
            stmt.setString(2, nazivProizvoda);
            stmt.setInt(3, kolicina);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<JavnaNabavka> getPoKlijentu(int klijentId) {
        List<JavnaNabavka> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select n.*, p.naziv_institucije as naziv_pobednika from javna_nabavka n " +
                "left join korisnik p on n.stamparija_pobednik_id = p.id " +
                "where n.klijent_id = ? order by n.datum_otvaranja desc"
            );
        ) {
            stmt.setInt(1, klijentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                JavnaNabavka n = mapRow(rs);
                n.setStavke(getStavke(n.getId()));
                lista.add(n);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public JavnaNabavka getById(int id) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select n.*, p.naziv_institucije as naziv_pobednika from javna_nabavka n " +
                "left join korisnik p on n.stamparija_pobednik_id = p.id " +
                "where n.id = ?"
            );
        ) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                JavnaNabavka n = mapRow(rs);
                n.setStavke(getStavke(n.getId()));
                return n;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<JavnaNabavka> getOtvorene() {
        List<JavnaNabavka> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select n.*, p.naziv_institucije as naziv_pobednika from javna_nabavka n " +
                "left join korisnik p on n.stamparija_pobednik_id = p.id " +
                "where n.status = 'OTVORENA' order by n.datum_otvaranja desc"
            );
        ) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                JavnaNabavka n = mapRow(rs);
                n.setStavke(getStavke(n.getId()));
                lista.add(n);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private List<StavkaNabavke> getStavke(int nabavkaId) {
        List<StavkaNabavke> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select * from stavka_nabavke where javna_nabavka_id = ?"
            );
        ) {
            stmt.setInt(1, nabavkaId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                StavkaNabavke s = new StavkaNabavke();
                s.setId(rs.getInt("id"));
                s.setJavnaNabavkaId(rs.getInt("javna_nabavka_id"));
                s.setNazivProizvoda(rs.getString("naziv_proizvoda"));
                s.setKolicina(rs.getInt("kolicina"));
                lista.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private JavnaNabavka mapRow(ResultSet rs) throws SQLException {
        JavnaNabavka n = new JavnaNabavka();
        n.setId(rs.getInt("id"));
        n.setKlijentId(rs.getInt("klijent_id"));
        Timestamp otvaranje = rs.getTimestamp("datum_otvaranja");
        n.setDatumOtvaranja(otvaranje != null ? otvaranje.toLocalDateTime() : null);
        n.setDatumZatvaranja(rs.getTimestamp("datum_zatvaranja").toLocalDateTime());
        n.setStatus(rs.getString("status"));
        n.setStamparijaPobednikId(rs.getObject("stamparija_pobednik_id", Integer.class));
        n.setNazivPobednika(rs.getString("naziv_pobednika"));
        n.setFakturaId(rs.getObject("faktura_id", Integer.class));
        return n;
    }

    @Override
    public List<Integer> getIstekleOtvorene() {
        List<Integer> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select id from javna_nabavka where status = 'OTVORENA' and datum_zatvaranja <= now()"
            );
        ) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                lista.add(rs.getInt("id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public boolean zatvoriNabavku(int nabavkaId, Integer stamparijaPobednikId, Integer fakturaId) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "update javna_nabavka set status = 'ZATVORENA', stamparija_pobednik_id = ?, faktura_id = ? where id = ?"
            );
        ) {
            if (stamparijaPobednikId != null) stmt.setInt(1, stamparijaPobednikId); else stmt.setNull(1, Types.INTEGER);
            if (fakturaId != null) stmt.setInt(2, fakturaId); else stmt.setNull(2, Types.INTEGER);
            stmt.setInt(3, nabavkaId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}