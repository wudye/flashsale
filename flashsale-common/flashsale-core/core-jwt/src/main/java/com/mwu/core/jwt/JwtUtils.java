package com.mwu.core.jwt;


import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;


public class JwtUtils {

    /**
     * key（按照签名算法的字节长度设置key）
     */
    private final static String SECRET_KEY = "0123456789_0123456789_0123456789";
    /**
     * 过期时间（毫秒单位）
     */
    private final static long TOKEN_EXPIRE_MILLIS = 1000 * 60 * 60 * 24;

    /**
     * 创建token
     *
     * @param
     * @return
     */



    public static void main(String[] args) throws InterruptedException {
        Map<String,Object> map = new HashMap<>();
        map.put("name", "test");
        map.put("age", "18");
        String token = createToken(map);
        System.out.println(token);
        Thread.sleep(2000);
        System.out.println(parseToken(token));
    }

    private static Map<String, Object> parseToken(String token) {
        return Jwts.parser()
                .verifyWith((SecretKey) generateKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private static String createToken(Map<String, Object> map) {
        long currentTimeMillis = System.currentTimeMillis();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .issuedAt(new Date(currentTimeMillis))
                .expiration(new Date(currentTimeMillis + TOKEN_EXPIRE_MILLIS))
                .claims(map)
                .signWith(generateKey())
                .compact();
    }

    private static Key generateKey() {
        return new SecretKeySpec(SECRET_KEY.getBytes(), 0, SECRET_KEY.length(), "HmacSHA256");
    }

    public static int verifyToken(String token) {
        try {
            Jwts.parser().verifyWith((SecretKey) generateKey()).build().parseSignedClaims(token);
            return 0;
        } catch (ExpiredJwtException e) {
            System.out.println(e.getMessage());
          //  log.warn(e.getMessage(), e);
            return 1;
        } catch (UnsupportedJwtException e) {
           // log.warn(e.getMessage(), e);
            System.out.println(e.getMessage());
            return 2;
        } catch (MalformedJwtException e) {
           // log.warn(e.getMessage(), e);
            System.out.println(e.getMessage());
            return 3;
        } catch (SignatureException e) {
            System.out.println(e.getMessage());
           // log.warn(e.getMessage(), e);
            return 4;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
           // log.warn(e.getMessage(), e);
            return 5;
        }
    }

}
