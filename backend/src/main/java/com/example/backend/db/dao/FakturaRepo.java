package com.example.backend.db.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.example.backend.db.DB;
import com.example.backend.models.Faktura;
import com.example.backend.models.StavkaFakture;

public class FakturaRepo implements IFakturaRepo {

    @Override
    public int kreirajFakturu(Faktura f) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into faktura (klijent_id, stamparija_id, status, ukupan_iznos) values (?, ?, 'NARUCENO', ?)",
                Statement.RETURN_GENERATED_KEYS
            );
        ) {
            stmt.setInt(1, f.getKlijentId());
            stmt.setInt(2, f.getStamparijaId());
            stmt.setBigDecimal(3, f.getUkupanIznos());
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
    public void dodajStavku(StavkaFakture s) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into stavka_fakture (faktura_id, proizvod_id, kolicina, boja, usluga_stampe_id, " +
                "tekst_za_stampu, slika_za_stampu, cena_po_komadu, ukupna_cena_stavke) " +
                "values (?, ?, ?, ?, ?, ?, ?, ?, ?)"
            );
        ) {
            stmt.setInt(1, s.getFakturaId());
            stmt.setInt(2, s.getProizvodId());
            stmt.setInt(3, s.getKolicina());
            stmt.setString(4, s.getBoja());
            if (s.getUslugaStampeId() != null) stmt.setInt(5, s.getUslugaStampeId()); else stmt.setNull(5, Types.INTEGER);
            stmt.setString(6, s.getTekstZaStampu());
            stmt.setString(7, s.getSlikaZaStampu());
            stmt.setBigDecimal(8, s.getCenaPoKomadu());
            stmt.setBigDecimal(9, s.getUkupnaCenaStavke());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Faktura> getPoKlijentu(int klijentId) {
        List<Faktura> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select f.*, k.naziv_institucije, k.ime, k.prezime from faktura f " +
                "join korisnik k on f.stamparija_id = k.id " +
                "where f.klijent_id = ? order by f.datum desc"
            );
        ) {
            stmt.setInt(1, klijentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Faktura f = mapRow(rs);
                f.setStavke(getStavke(f.getId()));
                lista.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public List<Faktura> getPoStampariji(int stamparijaId) {
        List<Faktura> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select f.*, k.naziv_institucije, k.ime, k.prezime from faktura f " +
                "join korisnik k on f.stamparija_id = k.id " +
                "where f.stamparija_id = ? order by f.datum desc"
            );
        ) {
            stmt.setInt(1, stamparijaId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Faktura f = mapRow(rs);
                f.setStavke(getStavke(f.getId()));
                lista.add(f);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public boolean promeniStatus(int fakturaId, String noviStatus) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("update faktura set status = ? where id = ?");
        ) {
            stmt.setString(1, noviStatus);
            stmt.setInt(2, fakturaId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private List<StavkaFakture> getStavke(int fakturaId) {
        List<StavkaFakture> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select sf.*, p.naziv as naziv_proizvoda, u.tip_stampe as naziv_usluge " +
                "from stavka_fakture sf " +
                "join proizvod p on sf.proizvod_id = p.id " +
                "left join usluga_stampe u on sf.usluga_stampe_id = u.id " +
                "where sf.faktura_id = ?"
            );
        ) {
            stmt.setInt(1, fakturaId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                StavkaFakture s = new StavkaFakture();
                s.setId(rs.getInt("id"));
                s.setFakturaId(rs.getInt("faktura_id"));
                s.setProizvodId(rs.getInt("proizvod_id"));
                s.setNazivProizvoda(rs.getString("naziv_proizvoda"));
                s.setKolicina(rs.getInt("kolicina"));
                s.setBoja(rs.getString("boja"));
                s.setUslugaStampeId(rs.getObject("usluga_stampe_id", Integer.class));
                s.setNazivUsluge(rs.getString("naziv_usluge"));
                s.setTekstZaStampu(rs.getString("tekst_za_stampu"));
                s.setSlikaZaStampu(rs.getString("slika_za_stampu"));
                s.setCenaPoKomadu(rs.getBigDecimal("cena_po_komadu"));
                s.setUkupnaCenaStavke(rs.getBigDecimal("ukupna_cena_stavke"));
                lista.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public int getUkupanBrojFaktura() {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("select count(*) as broj from faktura");
        ) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("broj");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public java.math.BigDecimal getUkupanPromet() {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select coalesce(sum(ukupan_iznos), 0) as promet from faktura where status != 'OTKAZANO'"
            );
        ) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getBigDecimal("promet");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return java.math.BigDecimal.ZERO;
    }

    @Override
    public java.util.Map<String, Integer> getBrojPoStatusu() {
        java.util.Map<String, Integer> mapa = new java.util.LinkedHashMap<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select status, count(*) as broj from faktura group by status"
            );
        ) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                mapa.put(rs.getString("status"), rs.getInt("broj"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return mapa;
    }

    @Override
    public Faktura getById(int id) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select f.*, " +
                "s.naziv_institucije as naziv_stamparije, " +
                "k.ime as ime_klijenta, k.prezime as prezime_klijenta, k.adresa as adresa_klijenta, " +
                "k.naziv_institucije as naziv_firme_klijenta, k.email as email_klijenta " +
                "from faktura f " +
                "join korisnik s on f.stamparija_id = s.id " +
                "join korisnik k on f.klijent_id = k.id " +
                "where f.id = ?"
            );
        ) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Faktura f = new Faktura();
                f.setId(rs.getInt("id"));
                f.setKlijentId(rs.getInt("klijent_id"));
                f.setStamparijaId(rs.getInt("stamparija_id"));

                String nazivStamparije = rs.getString("naziv_stamparije");
                f.setNazivStamparije(nazivStamparije);

                String nazivFirme = rs.getString("naziv_firme_klijenta");
                String imeKlijenta = nazivFirme != null ? nazivFirme
                        : rs.getString("ime_klijenta") + " " + rs.getString("prezime_klijenta");
                f.setImeKlijenta(imeKlijenta);
                f.setAdresaKlijenta(rs.getString("adresa_klijenta"));
                f.setEmailKlijenta(rs.getString("email_klijenta"));

                f.setStatus(rs.getString("status"));
                f.setUkupanIznos(rs.getBigDecimal("ukupan_iznos"));
                Timestamp ts = rs.getTimestamp("datum");
                f.setDatum(ts != null ? ts.toLocalDateTime() : null);
                f.setStavke(getStavke(f.getId()));
                return f;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Faktura mapRow(ResultSet rs) throws SQLException {
        Faktura f = new Faktura();
        f.setId(rs.getInt("id"));
        f.setKlijentId(rs.getInt("klijent_id"));
        f.setStamparijaId(rs.getInt("stamparija_id"));

        String nazivInstitucije = rs.getString("naziv_institucije");
        f.setNazivStamparije(nazivInstitucije != null ? nazivInstitucije
                : rs.getString("ime") + " " + rs.getString("prezime"));

        f.setStatus(rs.getString("status"));
        f.setUkupanIznos(rs.getBigDecimal("ukupan_iznos"));
        Timestamp ts = rs.getTimestamp("datum");
        f.setDatum(ts != null ? ts.toLocalDateTime() : null);
        return f;
    }

    @Override
    public int kreirajFakturaZaNabavku(int klijentId, int stamparijaId, BigDecimal ukupanIznos) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into faktura (klijent_id, stamparija_id, status, ukupan_iznos) values (?, ?, 'U_STAMPI', ?)",
                Statement.RETURN_GENERATED_KEYS
            );
        ) {
            stmt.setInt(1, klijentId);
            stmt.setInt(2, stamparijaId);
            stmt.setBigDecimal(3, ukupanIznos);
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
    public void dodajStavkuNabavke(int fakturaId, String nazivProizvoda, int kolicina, BigDecimal cenaPoKomadu) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into stavka_fakture_nabavka (faktura_id, naziv_proizvoda, kolicina, cena_po_komadu) values (?, ?, ?, ?)"
            );
        ) {
            stmt.setInt(1, fakturaId);
            stmt.setString(2, nazivProizvoda);
            stmt.setInt(3, kolicina);
            stmt.setBigDecimal(4, cenaPoKomadu);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}