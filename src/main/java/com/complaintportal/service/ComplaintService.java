package com.complaintportal.service;

import com.complaintportal.dto.ComplaintRequest;
import com.complaintportal.exception.ResourceNotFoundException;
import com.complaintportal.model.Complaint;
import com.complaintportal.model.Status;
import com.complaintportal.repository.ComplaintRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ComplaintService {

    @Autowired
    private ComplaintRepository complaintRepository;

    public Complaint createComplaint(ComplaintRequest request, String userId) {
        Complaint complaint = new Complaint();
        complaint.setTitle(request.getTitle());
        complaint.setDescription(request.getDescription());
        complaint.setIssueType(request.getIssueType());
        complaint.setStatus(Status.OPEN);
        complaint.setUserId(userId);
        complaint.setCreatedAt(LocalDateTime.now());
        complaint.setUpdatedAt(LocalDateTime.now());
        return complaintRepository.save(complaint);
    }

    public List<Complaint> getComplaintsByUser(String userId) {
        return complaintRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAllByOrderByCreatedAtDesc();
    }

    public Complaint updateComplaintByUser(String id, ComplaintRequest request, String userId) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));
        if (!complaint.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized action");
        }
        if (complaint.getStatus() != Status.OPEN) {
            throw new RuntimeException("Only OPEN complaints can be edited");
        }
        complaint.setTitle(request.getTitle());
        complaint.setDescription(request.getDescription());
        complaint.setIssueType(request.getIssueType());
        complaint.setUpdatedAt(LocalDateTime.now());
        return complaintRepository.save(complaint);
    }

    public void deleteComplaintByUser(String id, String userId) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));
        if (!complaint.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized action");
        }
        if (complaint.getStatus() != Status.OPEN) {
            throw new RuntimeException("Only OPEN complaints can be deleted");
        }
        complaintRepository.delete(complaint);
    }

    public Complaint adminUpdateComplaint(String id, Status status, String adminResponse) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));
        if (status != null) complaint.setStatus(status);
        if (adminResponse != null) complaint.setAdminResponse(adminResponse);
        complaint.setUpdatedAt(LocalDateTime.now());
        return complaintRepository.save(complaint);
    }
    
    public Complaint getComplaintById(String id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));
    }
}
