package com.deskflow.it;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="df_assets")
public class Asset {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=50) private String assetTag;
    @Column(nullable=false, length=120) private String name;
    @Column(nullable=false, length=60) private String category;
    @Column(length=100) private String brand;
    @Column(length=100) private String serialNumber;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30) private AssetStatus status;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="assigned_user_id") private AppUser assignedUser;
    private LocalDateTime createdAt;
    @Column(length=1000) private String notes;

    protected Asset(){}
    public Asset(String assetTag,String name,String category,String brand,String serialNumber,String notes){
        this.assetTag=assetTag;this.name=name;this.category=category;this.brand=brand;this.serialNumber=serialNumber;
        this.notes=notes;this.status=AssetStatus.AVAILABLE;
    }
    @PrePersist void prePersist(){if(createdAt==null)createdAt=LocalDateTime.now();}
    public Long getId(){return id;} public String getAssetTag(){return assetTag;} public String getName(){return name;}
    public String getCategory(){return category;} public String getBrand(){return brand;} public String getSerialNumber(){return serialNumber;}
    public AssetStatus getStatus(){return status;} public AppUser getAssignedUser(){return assignedUser;}
    public String getNotes(){return notes;} public void setStatus(AssetStatus v){status=v;}
    public void setAssignedUser(AppUser v){assignedUser=v;}
}
