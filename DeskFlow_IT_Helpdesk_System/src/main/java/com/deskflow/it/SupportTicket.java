package com.deskflow.it;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="df_tickets")
public class SupportTicket {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=24) private String ticketNumber;
    @Column(nullable=false, length=140) private String title;
    @Column(nullable=false, length=3000) private String description;
    @Column(nullable=false, length=50) private String category;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private Priority priority;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30) private TicketStatus status;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="requester_id") private AppUser requester;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="technician_id") private AppUser technician;
    @Column(nullable=false) private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @Column(length=3000) private String resolution;

    protected SupportTicket(){}
    public SupportTicket(String ticketNumber,String title,String description,String category,Priority priority,AppUser requester){
        this.ticketNumber=ticketNumber; this.title=title; this.description=description; this.category=category;
        this.priority=priority; this.requester=requester; this.status=TicketStatus.OPEN;
    }
    @PrePersist void prePersist(){if(createdAt==null)createdAt=LocalDateTime.now(); if(updatedAt==null)updatedAt=createdAt;}
    @PreUpdate void preUpdate(){updatedAt=LocalDateTime.now();}
    public Long getId(){return id;} public String getTicketNumber(){return ticketNumber;}
    public String getTitle(){return title;} public String getDescription(){return description;}
    public String getCategory(){return category;} public Priority getPriority(){return priority;}
    public TicketStatus getStatus(){return status;} public AppUser getRequester(){return requester;}
    public AppUser getTechnician(){return technician;} public LocalDateTime getCreatedAt(){return createdAt;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public String getResolution(){return resolution;}
    public void setTechnician(AppUser v){technician=v;} public void setStatus(TicketStatus v){status=v;}
    public void setPriority(Priority v){priority=v;} public void setResolution(String v){resolution=v;}
}
