package com.deskflow.it;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TicketRepository extends JpaRepository<SupportTicket,Long> {
 List<SupportTicket> findAllByOrderByCreatedAtDesc();
 List<SupportTicket> findByRequester_EmailOrderByCreatedAtDesc(String email);
 List<SupportTicket> findByTechnician_EmailOrderByCreatedAtDesc(String email);
 long countByStatus(TicketStatus status);
}
