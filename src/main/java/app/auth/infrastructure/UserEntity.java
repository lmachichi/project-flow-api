package app.auth.infrastructure;

import app.auth.domain.UserAccount;
import jakarta.persistence.*;

/** Modèle de persistance JPA du compte utilisateur. */
@Entity @Table(name="app_users")
public class UserEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false,unique=true,length=190) String email;
    @Column(name="password_hash",nullable=false,length=100) String passwordHash;
    protected UserEntity(){}
    UserEntity(UserAccount a){email=a.getEmail();passwordHash=a.getPasswordHash();}
    UserAccount toDomain(){return new UserAccount(email,passwordHash);}
}
