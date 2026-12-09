package com.deskflow.it;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.UUID;

@Controller
public class WebController {
    private final UserRepository users; private final TicketRepository tickets; private final AssetRepository assets;
    private final PasswordEncoder encoder;
    public WebController(UserRepository users,TicketRepository tickets,AssetRepository assets,PasswordEncoder encoder){
        this.users=users;this.tickets=tickets;this.assets=assets;this.encoder=encoder;
    }
    @GetMapping("/login") public String login(){return "login";}
    @GetMapping("/") public String home(Authentication auth,Model model){
        AppUser me=users.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        model.addAttribute("me",me);
        model.addAttribute("ticketCount",tickets.count());
        model.addAttribute("openCount",tickets.countByStatus(TicketStatus.OPEN)+tickets.countByStatus(TicketStatus.IN_PROGRESS));
        model.addAttribute("assetCount",assets.count());
        model.addAttribute("recentTickets", me.getRole()==Role.EMPLOYEE ?
            tickets.findByRequester_EmailOrderByCreatedAtDesc(me.getEmail()).stream().limit(5).toList():
            tickets.findAllByOrderByCreatedAtDesc().stream().limit(8).toList());
        model.addAttribute("assets", me.getRole()==Role.EMPLOYEE ?
            assets.findByAssignedUser_EmailOrderByAssetTagAsc(me.getEmail()).stream().limit(5).toList():
            assets.findAllByOrderByAssetTagAsc().stream().limit(5).toList());
        return "dashboard";
    }
    @GetMapping("/employee/tickets/new") public String newTicket(Model model){model.addAttribute("form",new TicketForm());return "ticket-new";}
    @PostMapping("/employee/tickets") public String createTicket(@Valid @ModelAttribute("form") TicketForm form,BindingResult result,
        Authentication auth,RedirectAttributes flash,Model model){
        if(result.hasErrors())return "ticket-new";
        AppUser requester=users.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        String number="DF-"+UUID.randomUUID().toString().replace("-","").substring(0,8).toUpperCase();
        tickets.save(new SupportTicket(number,form.title,form.description,form.category,form.priority,requester));
        flash.addFlashAttribute("success","Your support ticket has been submitted.");
        return "redirect:/tickets";
    }
    @GetMapping("/tickets") public String ticketList(Authentication auth,Model model){
        AppUser me=users.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        model.addAttribute("tickets",me.getRole()==Role.EMPLOYEE ?
            tickets.findByRequester_EmailOrderByCreatedAtDesc(me.getEmail()):
            me.getRole()==Role.TECHNICIAN ? tickets.findByTechnician_EmailOrderByCreatedAtDesc(me.getEmail()):
            tickets.findAllByOrderByCreatedAtDesc());
        return "tickets";
    }
    @GetMapping("/tickets/{id}") public String ticketDetail(@PathVariable Long id,Authentication auth,Model model){
        SupportTicket t=tickets.findById(id).orElseThrow();
        AppUser me=users.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        if(me.getRole()==Role.EMPLOYEE && !t.getRequester().getId().equals(me.getId())) throw new org.springframework.security.access.AccessDeniedException("Not your ticket");
        model.addAttribute("ticket",t);model.addAttribute("technicians",users.findByRoleOrderByFullNameAsc(Role.TECHNICIAN));
        model.addAttribute("statuses",TicketStatus.values());model.addAttribute("priorities",Priority.values());
        return "ticket-detail";
    }
    @PostMapping("/tickets/{id}/update") public String updateTicket(@PathVariable Long id,@RequestParam TicketStatus status,
        @RequestParam(required=false) Long technicianId,@RequestParam(required=false) Priority priority,
        @RequestParam(required=false) String resolution,Authentication auth,RedirectAttributes flash){
        SupportTicket t=tickets.findById(id).orElseThrow();
        AppUser me=users.findByEmailIgnoreCase(auth.getName()).orElseThrow();
        if(me.getRole()==Role.EMPLOYEE && !t.getRequester().getId().equals(me.getId())) throw new org.springframework.security.access.AccessDeniedException("Not your ticket");
        if(me.getRole()!=Role.EMPLOYEE){
            t.setStatus(status);if(priority!=null)t.setPriority(priority);
            if(technicianId!=null)t.setTechnician(users.findById(technicianId).orElseThrow());
            if(resolution!=null)t.setResolution(resolution.trim().isEmpty()?null:resolution.trim());
            tickets.save(t);flash.addFlashAttribute("success","Ticket updated.");
        }
        return "redirect:/tickets/"+id;
    }
    @GetMapping("/assets") public String assetList(Model model){model.addAttribute("assets",assets.findAllByOrderByAssetTagAsc());return "assets";}
    @GetMapping("/admin/assets/new") public String newAsset(Model model){model.addAttribute("form",new AssetForm());return "asset-new";}
    @PostMapping("/admin/assets") public String createAsset(@Valid @ModelAttribute("form") AssetForm form,BindingResult result,RedirectAttributes flash){
        if(result.hasErrors())return "asset-new";
        assets.save(new Asset(form.assetTag,form.name,form.category,form.brand,form.serialNumber,form.notes));
        flash.addFlashAttribute("success","Asset registered.");return "redirect:/assets";
    }
    @PostMapping("/admin/assets/{id}/assign") public String assignAsset(@PathVariable Long id,@RequestParam(required=false) Long userId,RedirectAttributes flash){
        Asset a=assets.findById(id).orElseThrow();
        if(userId==null){a.setAssignedUser(null);a.setStatus(AssetStatus.AVAILABLE);}
        else{a.setAssignedUser(users.findById(userId).orElseThrow());a.setStatus(AssetStatus.ASSIGNED);}
        assets.save(a);flash.addFlashAttribute("success","Asset assignment updated.");return "redirect:/assets";
    }
    @GetMapping("/admin/users/new") public String newUser(Model model){model.addAttribute("form",new UserForm());model.addAttribute("roles",Role.values());return "user-new";}
    @PostMapping("/admin/users") public String createUser(@Valid @ModelAttribute("form") UserForm form,BindingResult result,Model model,RedirectAttributes flash){
        if(users.findByEmailIgnoreCase(form.email).isPresent())result.rejectValue("email","duplicate","Email already exists");
        if(result.hasErrors()){model.addAttribute("roles",Role.values());return "user-new";}
        users.save(new AppUser(form.fullName,form.email,encoder.encode(form.password),form.role));
        flash.addFlashAttribute("success","User account created.");return "redirect:/";
    }
    public static class TicketForm {
        @NotBlank @Size(max=140) public String title;
        @NotBlank @Size(max=3000) public String description;
        @NotBlank public String category="Hardware";
        public Priority priority=Priority.MEDIUM;
        public String getTitle(){return title;} public void setTitle(String v){title=v;}
        public String getDescription(){return description;} public void setDescription(String v){description=v;}
        public String getCategory(){return category;} public void setCategory(String v){category=v;}
        public Priority getPriority(){return priority;} public void setPriority(Priority v){priority=v;}
    }
    public static class AssetForm {
        @NotBlank @Size(max=50) public String assetTag;
        @NotBlank @Size(max=120) public String name;
        @NotBlank public String category;
        public String brand;public String serialNumber;public String notes;
        public String getAssetTag(){return assetTag;} public void setAssetTag(String v){assetTag=v;}
        public String getName(){return name;} public void setName(String v){name=v;}
        public String getCategory(){return category;} public void setCategory(String v){category=v;}
        public String getBrand(){return brand;} public void setBrand(String v){brand=v;}
        public String getSerialNumber(){return serialNumber;} public void setSerialNumber(String v){serialNumber=v;}
        public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
    }
    public static class UserForm {
        @NotBlank @Size(max=100) public String fullName;
        @Email @NotBlank public String email;
        @NotBlank @Size(min=8,max=100) public String password;
        public Role role=Role.EMPLOYEE;
        public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
        public String getEmail(){return email;} public void setEmail(String v){email=v;}
        public String getPassword(){return password;} public void setPassword(String v){password=v;}
        public Role getRole(){return role;} public void setRole(Role v){role=v;}
    }
}
