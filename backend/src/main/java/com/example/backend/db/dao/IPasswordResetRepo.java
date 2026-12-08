package com.example.backend.db.dao;

import com.example.backend.models.PasswordResetToken;

public interface IPasswordResetRepo {
    void kreirajToken(int korisnikId, String token, java.time.LocalDateTime datumIsteka);
    PasswordResetToken getByToken(String token);
    void oznaciIskoriscenim(int tokenId);
}