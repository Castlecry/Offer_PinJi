package org.ccpinji.newpinji.dto;

public class JobApplicationUpdateRequest {
    private String status; // 用户可主动撤回（如支持）
    private String reviewNotes;
    // getter/setter
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReviewNotes() { return reviewNotes; }
    public void setReviewNotes(String reviewNotes) { this.reviewNotes = reviewNotes; }
} 