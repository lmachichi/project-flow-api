package app.auth.domain;

/** Modèle de domaine représentant un compte authentifiable. */
public class UserAccount {
    private Long id; private final String email; private final String passwordHash;
    protected UserAccount(){email=null;passwordHash=null;}
    public UserAccount(String email,String passwordHash){this.email=email;this.passwordHash=passwordHash;}
    public Long getId(){return id;} public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;}
}
