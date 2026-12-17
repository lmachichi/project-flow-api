package app.auth.application;

import app.auth.api.AuthController.TokenResponse;
import app.auth.domain.UserAccount;
import app.auth.infrastructure.UserRepository;
import app.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Cas d'utilisation d'inscription et de connexion. */
@Service @Transactional
public class AuthService {
    private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthService(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
    public TokenResponse register(String rawEmail,String password){String email=normalize(rawEmail);if(users.existsByEmail(email))throw new ResponseStatusException(HttpStatus.CONFLICT,"Adresse déjà utilisée");users.save(new UserAccount(email,encoder.encode(password)));return token(email);}
    public TokenResponse login(String rawEmail,String password){String email=normalize(rawEmail);UserAccount user=users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Identifiants invalides"));if(!encoder.matches(password,user.getPasswordHash()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Identifiants invalides");return token(email);}
    private TokenResponse token(String email){return new TokenResponse(jwt.issue(email),"Bearer");}
    private String normalize(String email){return email.trim().toLowerCase();}
}
