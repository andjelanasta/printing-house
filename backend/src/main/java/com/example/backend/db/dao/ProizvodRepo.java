package com.example.backend.db.dao;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.example.backend.db.DB;
import com.example.backend.models.Proizvod;
import com.example.backend.models.UslugaStampe;

public class ProizvodRepo implements IProizvodRepo {

    @Override
    public List<Proizvod> getPoStampariji(int stamparijaId) {
        List<Proizvod> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select p.*, pk.naziv as naziv_potkategorije, k.naziv as naziv_kategorije " +
                "from proizvod p " +
                "join potkategorija pk on p.potkategorija_id = pk.id " +
                "join kategorija k on pk.kategorija_id = k.id " +
                "where p.stamparija_id = ? order by p.naziv"
            );
        ) {
            stmt.setInt(1, stamparijaId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Proizvod p = mapRow(rs);
                p.setBoje(getBoje(p.getId()));
                p.setUslugeStampe(getUsluge(p.getId()));
                lista.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public Proizvod getById(int id) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select p.*, pk.naziv as naziv_potkategorije, k.naziv as naziv_kategorije " +
                "from proizvod p " +
                "join potkategorija pk on p.potkategorija_id = pk.id " +
                "join kategorija k on pk.kategorija_id = k.id " +
                "where p.id = ?"
            );
        ) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Proizvod p = mapRow(rs);
                p.setBoje(getBoje(p.getId()));
                p.setUslugeStampe(getUsluge(p.getId()));
                return p;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public int dodaj(Proizvod p) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into proizvod (sifra, naziv, opis, potkategorija_id, stamparija_id, jedinicna_cena, kolicina_na_lageru, slika_url, aktivan) " +
                "values (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS
            );
        ) {
            stmt.setString(1, p.getSifra());
            stmt.setString(2, p.getNaziv());
            stmt.setString(3, p.getOpis());
            stmt.setInt(4, p.getPotkategorijaId());
            stmt.setInt(5, p.getStamparijaId());
            stmt.setBigDecimal(6, p.getJedinicnaCena());
            stmt.setInt(7, p.getKolicinaNaLageru());
            stmt.setString(8, p.getSlikaUrl());
            stmt.setBoolean(9, p.isAktivan());

            int redovaIzmenjeno = stmt.executeUpdate();
            if (redovaIzmenjeno > 0) {
                ResultSet keys = stmt.getGeneratedKeys();
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public void dodajBoju(int proizvodId, String boja) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into proizvod_boja (proizvod_id, boja) values (?, ?)"
            );
        ) {
            stmt.setInt(1, proizvodId);
            stmt.setString(2, boja);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void dodajUslugu(int proizvodId, String tipStampe, BigDecimal cena, Integer maxSirina, Integer maxVisina) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "insert into usluga_stampe (proizvod_id, tip_stampe, dodatna_cena_po_komadu, max_sirina_mm, max_visina_mm) " +
                "values (?, ?, ?, ?, ?)"
            );
        ) {
            stmt.setInt(1, proizvodId);
            stmt.setString(2, tipStampe);
            stmt.setBigDecimal(3, cena);
            if (maxSirina != null) stmt.setInt(4, maxSirina); else stmt.setNull(4, Types.INTEGER);
            if (maxVisina != null) stmt.setInt(5, maxVisina); else stmt.setNull(5, Types.INTEGER);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean obrisi(int id) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("delete from proizvod where id = ?");
        ) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private List<String> getBoje(int proizvodId) {
        List<String> boje = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("select boja from proizvod_boja where proizvod_id = ?");
        ) {
            stmt.setInt(1, proizvodId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                boje.add(rs.getString("boja"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return boje;
    }

    private List<UslugaStampe> getUsluge(int proizvodId) {
        List<UslugaStampe> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("select * from usluga_stampe where proizvod_id = ?");
        ) {
            stmt.setInt(1, proizvodId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                UslugaStampe u = new UslugaStampe();
                u.setId(rs.getInt("id"));
                u.setProizvodId(rs.getInt("proizvod_id"));
                u.setTipStampe(rs.getString("tip_stampe"));
                u.setDodatnaCenaPoKomadu(rs.getBigDecimal("dodatna_cena_po_komadu"));
                u.setMaxSirinaMm((Integer) rs.getObject("max_sirina_mm"));
                u.setMaxVisinaMm((Integer) rs.getObject("max_visina_mm"));
                lista.add(u);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    private Proizvod mapRow(ResultSet rs) throws SQLException {
        Proizvod p = new Proizvod();
        p.setId(rs.getInt("id"));
        p.setSifra(rs.getString("sifra"));
        p.setNaziv(rs.getString("naziv"));
        p.setOpis(rs.getString("opis"));
        p.setPotkategorijaId(rs.getInt("potkategorija_id"));
        p.setNazivPotkategorije(rs.getString("naziv_potkategorije"));
        p.setNazivKategorije(rs.getString("naziv_kategorije"));
        p.setStamparijaId(rs.getInt("stamparija_id"));
        p.setJedinicnaCena(rs.getBigDecimal("jedinicna_cena"));
        p.setKolicinaNaLageru(rs.getInt("kolicina_na_lageru"));
        p.setSlikaUrl(rs.getString("slika_url"));
        p.setAktivan(rs.getBoolean("aktivan"));
        return p;
    }


    @Override
    public List<Proizvod> pretraga(String tekst, Integer kategorijaId, Integer potkategorijaId,
                                    BigDecimal cenaOd, BigDecimal cenaDo, String sortiranje) {
        List<Proizvod> lista = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
            "select p.*, pk.naziv as naziv_potkategorije, k.naziv as naziv_kategorije " +
            "from proizvod p " +
            "join potkategorija pk on p.potkategorija_id = pk.id " +
            "join kategorija k on pk.kategorija_id = k.id " +
            "where p.aktivan = true "
        );

        if (tekst != null && !tekst.isBlank()) {
            sql.append("and (p.naziv like ? or p.opis like ?) ");
        }
        if (kategorijaId != null) {
            sql.append("and k.id = ? ");
        }
        if (potkategorijaId != null) {
            sql.append("and pk.id = ? ");
        }
        if (cenaOd != null) {
            sql.append("and p.jedinicna_cena >= ? ");
        }
        if (cenaDo != null) {
            sql.append("and p.jedinicna_cena <= ? ");
        }

        if ("cena_rastuce".equals(sortiranje)) {
            sql.append("order by p.jedinicna_cena asc");
        } else if ("cena_opadajuce".equals(sortiranje)) {
            sql.append("order by p.jedinicna_cena desc");
        } else if ("naziv".equals(sortiranje)) {
            sql.append("order by p.naziv asc");
        } else {
            sql.append("order by p.id desc");
        }

        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql.toString());
        ) {
            int idx = 1;
            if (tekst != null && !tekst.isBlank()) {
                stmt.setString(idx++, "%" + tekst + "%");
                stmt.setString(idx++, "%" + tekst + "%");
            }
            if (kategorijaId != null) {
                stmt.setInt(idx++, kategorijaId);
            }
            if (potkategorijaId != null) {
                stmt.setInt(idx++, potkategorijaId);
            }
            if (cenaOd != null) {
                stmt.setBigDecimal(idx++, cenaOd);
            }
            if (cenaDo != null) {
                stmt.setBigDecimal(idx++, cenaDo);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Proizvod p = mapRow(rs);
                p.setBoje(getBoje(p.getId()));
                p.setUslugeStampe(getUsluge(p.getId()));
                lista.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public List<Proizvod> getTop(int limit) {
        List<Proizvod> lista = new ArrayList<>();
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select p.*, pk.naziv as naziv_potkategorije, k.naziv as naziv_kategorije, " +
                "count(o.id) as broj_lajkova " +
                "from proizvod p " +
                "join potkategorija pk on p.potkategorija_id = pk.id " +
                "join kategorija k on pk.kategorija_id = k.id " +
                "left join ocena_proizvoda o on o.proizvod_id = p.id and o.tip = 'LIKE' " +
                "where p.aktivan = true " +
                "group by p.id order by broj_lajkova desc, p.id desc limit ?"
            );
        ) {
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Proizvod p = mapRow(rs);
                p.setBoje(getBoje(p.getId()));
                p.setUslugeStampe(getUsluge(p.getId()));
                lista.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    @Override
    public int getBrojLajkova(int proizvodId) {
        return brojOcena(proizvodId, "LIKE");
    }

    @Override
    public int getBrojDislajkova(int proizvodId) {
        return brojOcena(proizvodId, "DISLIKE");
    }

    private int brojOcena(int proizvodId, String tip) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "select count(*) as broj from ocena_proizvoda where proizvod_id = ? and tip = ?"
            );
        ) {
            stmt.setInt(1, proizvodId);
            stmt.setString(2, tip);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("broj");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int getUkupanBrojProizvoda() {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("select count(*) as broj from proizvod where aktivan = true");
        ) {
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("broj");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public boolean izmeni(Proizvod p) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                "update proizvod set sifra = ?, naziv = ?, opis = ?, potkategorija_id = ?, " +
                "jedinicna_cena = ?, kolicina_na_lageru = ? where id = ?"
            );
        ) {
            stmt.setString(1, p.getSifra());
            stmt.setString(2, p.getNaziv());
            stmt.setString(3, p.getOpis());
            stmt.setInt(4, p.getPotkategorijaId());
            stmt.setBigDecimal(5, p.getJedinicnaCena());
            stmt.setInt(6, p.getKolicinaNaLageru());
            stmt.setInt(7, p.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public void obrisiSveBoje(int proizvodId) {
        try (
            Connection conn = DB.source().getConnection();
            PreparedStatement stmt = conn.prepareStatement("delete from proizvod_boja where proizvod_id = ?");
        ) {
            stmt.setInt(1, proizvodId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}