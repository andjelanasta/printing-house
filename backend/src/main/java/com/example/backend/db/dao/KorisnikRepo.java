package com.example.backend.db.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.example.backend.db.DB;
import com.example.backend.models.Korisnik;
import com.example.backend.util.PasswordUtil;

public class KorisnikRepo implements IKorisnikRepo {

    @Override
    public int brojStamparija() {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select count(*) as broj from korisnik where tip_korisnika = 'STAMPAR' and status = 'ODOBREN'"
            );
        ) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("broj");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public Korisnik getByKorisnickoIme(String korisnickoIme) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select * from korisnik where korisnicko_ime = ?"
            );
        ) {
            stmt.setString(1, korisnickoIme);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Korisnik mapRow(ResultSet rs) throws SQLException {
        Korisnik k = new Korisnik();
        k.setId(rs.getInt("id"));
        k.setKorisnickoIme(rs.getString("korisnicko_ime"));
        k.setLozinka(rs.getString("lozinka"));
        k.setIme(rs.getString("ime"));
        k.setPrezime(rs.getString("prezime"));
        k.setTelefon(rs.getString("telefon"));
        k.setEmail(rs.getString("email"));
        k.setProfilnaSlika(rs.getString("profilna_slika"));
        k.setTipKorisnika(rs.getString("tip_korisnika"));
        k.setStatus(rs.getString("status"));
        k.setNazivInstitucije(rs.getString("naziv_institucije"));
        k.setAdresa(rs.getString("adresa"));
        k.setMaticniBroj(rs.getString("maticni_broj"));
        k.setPib(rs.getString("pib"));
        k.setLatitude(rs.getObject("latitude", Double.class));
        k.setLongitude(rs.getObject("longitude", Double.class));    
        return k;
    }

    @Override
    public Korisnik login(String korisnickoIme, String lozinka) {
        Korisnik k = getByKorisnickoIme(korisnickoIme);
        if (k == null) {
            return null; // korisnik ne postoji
        }
        if (!PasswordUtil.matches(lozinka, k.getLozinka())) {
            return null; // pogresna lozinka
        }
        if (!"ODOBREN".equals(k.getStatus())) {
            return null; // nalog jos nije odobren od strane admina
        }
        return k;
    }

    @Override
    public boolean existsByKorisnickoIme(String korisnickoIme) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select count(*) as broj from korisnik where korisnicko_ime = ?"
            );
        ) {
            stmt.setString(1, korisnickoIme);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("broj") > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean existsByEmail(String email) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select count(*) as broj from korisnik where email = ?"
            );
        ) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("broj") > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean registrujKlijentaFizickoLice(Korisnik k) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into korisnik (korisnicko_ime, lozinka, ime, prezime, telefon, email, profilna_slika, tip_korisnika, status) " +
                "values (?, ?, ?, ?, ?, ?, ?, 'KLIJENT_FIZICKO', 'NA_CEKANJU')"
            );
        ) {
            stmt.setString(1, k.getKorisnickoIme());
            stmt.setString(2, k.getLozinka()); // vec hesirana pre poziva ove metode
            stmt.setString(3, k.getIme());
            stmt.setString(4, k.getPrezime());
            stmt.setString(5, k.getTelefon());
            stmt.setString(6, k.getEmail());
            stmt.setString(7, k.getProfilnaSlika());

            int redovaIzmenjeno = stmt.executeUpdate();
            return redovaIzmenjeno > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean registrujPravnoLiceIliStampara(Korisnik k) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into korisnik (korisnicko_ime, lozinka, ime, prezime, telefon, email, profilna_slika, " +
                "tip_korisnika, status, naziv_institucije, adresa, maticni_broj, pib) " +
                "values (?, ?, ?, ?, ?, ?, ?, ?, 'NA_CEKANJU', ?, ?, ?, ?)"
            );
        ) {
            stmt.setString(1, k.getKorisnickoIme());
            stmt.setString(2, k.getLozinka());
            stmt.setString(3, k.getIme());
            stmt.setString(4, k.getPrezime());
            stmt.setString(5, k.getTelefon());
            stmt.setString(6, k.getEmail());
            stmt.setString(7, k.getProfilnaSlika());
            stmt.setString(8, k.getTipKorisnika());
            stmt.setString(9, k.getNazivInstitucije());
            stmt.setString(10, k.getAdresa());
            stmt.setString(11, k.getMaticniBroj());
            stmt.setString(12, k.getPib());

            int redovaIzmenjeno = stmt.executeUpdate();
            return redovaIzmenjeno > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<Korisnik> getTopStamparije(int limit) {
        List<Korisnik> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select k.*, count(p.id) as broj_proizvoda from korisnik k " +
                "left join proizvod p on p.stamparija_id = k.id " +
                "where k.tip_korisnika = 'STAMPAR' and k.status = 'ODOBREN' " +
                "group by k.id order by broj_proizvoda desc limit ?"
            );
        ) {
            stmt.setInt(1, limit);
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
    public boolean existsByMaticniBroj(String maticniBroj) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select count(*) as broj from korisnik where maticni_broj = ?"
            );
        ) {
            stmt.setString(1, maticniBroj);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("broj") > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean existsByPib(String pib) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select count(*) as broj from korisnik where pib = ?"
            );
        ) {
            stmt.setString(1, pib);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("broj") > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    @Override
    public List<Korisnik> getNaCekanju() {
        List<Korisnik> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select * from korisnik where status = 'NA_CEKANJU' order by datum_registracije"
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
    public List<Korisnik> getSveOsimAdmina() {
        List<Korisnik> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select * from korisnik where tip_korisnika != 'ADMIN' order by tip_korisnika, prezime"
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
    public boolean promeniStatus(int korisnikId, String noviStatus) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("update korisnik set status = ? where id = ?");
        ) {
            stmt.setString(1, noviStatus);
            stmt.setInt(2, korisnikId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean obrisiKorisnika(int korisnikId) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("delete from korisnik where id = ?");
        ) {
            stmt.setInt(1, korisnikId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public int getBrojPoTipu(String tip) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select count(*) as broj from korisnik where tip_korisnika = ? and status = 'ODOBREN'"
            );
        ) {
            stmt.setString(1, tip);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("broj");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int getUkupanBrojKorisnika() {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select count(*) as broj from korisnik where tip_korisnika != 'ADMIN' and status = 'ODOBREN'"
            );
        ) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("broj");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }


    @Override
    public Korisnik getByEmail(String email) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("select * from korisnik where email = ?");
        ) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean promeniLozinku(int korisnikId, String novaLozinkaHash) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("update korisnik set lozinka = ? where id = ?");
        ) {
            stmt.setString(1, novaLozinkaHash);
            stmt.setInt(2, korisnikId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean izmeniProfil(Korisnik k) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "update korisnik set ime = ?, prezime = ?, telefon = ?, email = ?, " +
                "naziv_institucije = ?, adresa = ?, latitude = ?, longitude = ? where id = ?"
            );
        ) {
            stmt.setString(1, k.getIme());
            stmt.setString(2, k.getPrezime());
            stmt.setString(3, k.getTelefon());
            stmt.setString(4, k.getEmail());
            stmt.setString(5, k.getNazivInstitucije());
            stmt.setString(6, k.getAdresa());
            if (k.getLatitude() != null) stmt.setDouble(7, k.getLatitude()); else stmt.setNull(7, Types.DOUBLE);
            if (k.getLongitude() != null) stmt.setDouble(8, k.getLongitude()); else stmt.setNull(8, Types.DOUBLE);
            stmt.setInt(9, k.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean izmeniProfilnuSliku(int korisnikId, String imeSlike) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "update korisnik set profilna_slika = ? where id = ?"
            );
        ) {
            stmt.setString(1, imeSlike);
            stmt.setInt(2, korisnikId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public Korisnik getById(int id) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("select * from korisnik where id = ?");
        ) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}