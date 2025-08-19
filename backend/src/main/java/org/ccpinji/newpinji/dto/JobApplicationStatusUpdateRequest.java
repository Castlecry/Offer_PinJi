package org.ccpinji.newpinji.dto;

public class JobApplicationStatusUpdateRequest {
    private String status; // reviewing, accepted, rejected
    private String reviewNotes;
    // getter/setter
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReviewNotes() { return reviewNotes; }
    public void setReviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; }
} 