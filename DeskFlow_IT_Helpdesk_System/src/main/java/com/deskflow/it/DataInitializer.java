package com.deskflow.it;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean CommandLineRunner seedDemoData(UserRepository users,TicketRepository tickets,AssetRepository assets,PasswordEncoder encoder){
        return args -> {
            if(users.count()==0){
                AppUser admin=users.save(new AppUser("DeskFlow Administrator","admin@deskflow.local",encoder.encode("AdminDemo2026!"),Role.ADMIN));
                AppUser tech=users.save(new AppUser("Jordan Adeyemi","tech@deskflow.local",encoder.encode("TechDemo2026!"),Role.TECHNICIAN));
                AppUser employee=users.save(new AppUser("Alex Morgan","employee@deskflow.local",encoder.encode("EmployeeDemo2026!"),Role.EMPLOYEE));
                tickets.save(new SupportTicket("DF-DEMO1001","Laptop will not connect to Wi-Fi","The office laptop cannot connect to the staff wireless network.","Network",Priority.HIGH,employee));
                assets.save(new Asset("AST-0001","HP ProBook 450","Laptop","HP","DEMO-SN-001","Demo inventory record"));
                // Keep the demo technician account available for ticket assignment.
            }
        };
    }
}
