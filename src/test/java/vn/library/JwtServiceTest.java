package vn.library;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import vn.library.security.JwtService;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    @Test
    void validatesSignedToken() {
        JwtService jwt = new JwtService("", 60000);
        String token = jwt.generateToken("user");
        assertEquals("user", jwt.getUsername(token));
        JwtService otherKey = new JwtService("", 60000);
        assertThrows(JwtException.class, () -> otherKey.getUsername(token));
    }

    @Test
    void rejectsExpiredToken() {
        JwtService jwt = new JwtService("", -60000);
        String token = jwt.generateToken("user");
        assertThrows(JwtException.class, () -> jwt.getUsername(token));
    }
}
