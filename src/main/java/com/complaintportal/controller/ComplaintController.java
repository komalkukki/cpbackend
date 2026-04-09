package com.complaintportal.controller;

import com.complaintportal.dto.ComplaintRequest;
import com.complaintportal.dto.MessageResponse;
import com.complaintportal.model.Complaint;
import com.complaintportal.model.Status;
import com.complaintportal.security.UserDetailsImpl;
import com.complaintportal.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    @Autowired
    private ComplaintService complaintService;

    private String getUserId(Authentication auth) {
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        return userDetails.getId();
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> createComplaint(@Valid @RequestBody ComplaintRequest request, Authentication auth) {
        Complaint complaint = complaintService.createComplaint(request, getUserId(auth));
        return ResponseEntity.ok(complaint);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getMyComplaints(Authentication auth) {
        List<Complaint> complaints = complaintService.getComplaintsByUser(getUserId(auth));
        return ResponseEntity.ok(complaints);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> getComplaint(@PathVariable String id, Authentication auth) {
        Complaint complaint = complaintService.getComplaintById(id);
        UserDetailsImpl userDetails = (UserDetailsImpl) auth.getPrincipal();
        boolean isAdmin = userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if(!isAdmin && !complaint.getUserId().equals(userDetails.getId())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Unauthorized action"));
        }
        return ResponseEntity.ok(complaint);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> updateComplaint(@PathVariable String id, @Valid @RequestBody ComplaintRequest request, Authentication auth) {
        try {
            Complaint updated = complaintService.updateComplaintByUser(id, request, getUserId(auth));
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> deleteComplaint(@PathVariable String id, Authentication auth) {
        try {
            complaintService.deleteComplaintByUser(id, getUserId(auth));
            return ResponseEntity.ok(new MessageResponse("Complaint deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getAllComplaints() {
        return ResponseEntity.ok(complaintService.getAllComplaints());
    }

    @PutMapping("/{id}/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> adminUpdateComplaint(@PathVariable String id, @RequestBody Map<String, String> payload) {
        try {
            Status status = payload.containsKey("status") ? Status.valueOf(payload.get("status")) : null;
            String response = payload.get("adminResponse");
            Complaint updated = complaintService.adminUpdateComplaint(id, status, response);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
