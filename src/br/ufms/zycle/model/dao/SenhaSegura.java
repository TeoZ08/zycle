package br.ufms.zycle.model.dao;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

final class SenhaSegura {
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACOES = 120_000;
    private static final int TAMANHO_HASH_BITS = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private SenhaSegura() {
    }

    static String[] gerar(String senha) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return new String[]{Base64.getEncoder().encodeToString(gerarHash(senha, salt)),
                Base64.getEncoder().encodeToString(salt)};
    }

    static boolean verificar(String senha, String hashBase64, String saltBase64) {
        try {
            byte[] salt = Base64.getDecoder().decode(saltBase64);
            byte[] esperado = Base64.getDecoder().decode(hashBase64);
            byte[] calculado = gerarHash(senha, salt);
            return MessageDigest.isEqual(esperado, calculado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] gerarHash(String senha, byte[] salt) {
        char[] caracteres = senha == null ? new char[0] : senha.toCharArray();
        PBEKeySpec especificacao = new PBEKeySpec(caracteres, salt, ITERACOES, TAMANHO_HASH_BITS);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(especificacao).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possível proteger a senha.", e);
        } finally {
            especificacao.clearPassword();
            java.util.Arrays.fill(caracteres, '\0');
        }
    }
}
