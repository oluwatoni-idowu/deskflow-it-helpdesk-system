package com.deskflow.it;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="df_users")
public class AppUser {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, length=100) private String fullName;
    @Column(nullable=false, unique=true, length=150) private String email;
    @Column(nullable=false) private String password;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private Role role;
    @Column(nullable=false) private LocalDateTime createdAt;

    protected AppUser() {}
    public AppUser(String fullName, String email, String password, Role role) {
        this.fullName=fullName; this.email=email.toLowerCase().trim(); this.password=password; this.role=role;
    }
    @PrePersist void prePersist(){ if(createdAt==null) createdAt=LocalDateTime.now(); }
    public Long getId(){return id;} public String getFullName(){return fullName;}
    public String getEmail(){return email;} public String getPassword(){return password;}
    public Role getRole(){return role;} public LocalDateTime getCreatedAt(){return createdAt;}
    public void setFullName(String v){fullName=v;} public void setEmail(String v){email=v.toLowerCase().trim();}
    public void setPassword(String v){password=v;} public void setRole(Role v){role=v;}
}
