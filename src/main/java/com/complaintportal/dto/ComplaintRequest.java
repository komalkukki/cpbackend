package com.complaintportal.dto;

import com.complaintportal.model.IssueType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ComplaintRequest {
    @NotBlank
    private String title;
    @NotBlank
    private String description;
    @NotNull
    private IssueType issueType;
    
    public ComplaintRequest() {}
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public IssueType getIssueType() { return issueType; }
    public void setIssueType(IssueType issueType) { this.issueType = issueType; }
}
