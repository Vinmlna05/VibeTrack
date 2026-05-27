package com.vibetrack.app.data.model;
import java.util.List;
public class DailyLog {
    private String id;
    private String userId;
    private String dateString;
    private String moodEmoji;
    private int energyLevel;
    private List<String> tags;
    private String notes;
    private long timestamp;
    public DailyLog() {}
    public DailyLog(String id, String userId, String dateString, String moodEmoji,
                    int energyLevel, List<String> tags, String notes, long timestamp) {
        this.id = id;
        this.userId = userId;
        this.dateString = dateString;
        this.moodEmoji = moodEmoji;
        this.energyLevel = energyLevel;
        this.tags = tags;
        this.notes = notes;
        this.timestamp = timestamp;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getDateString() { return dateString; }
    public void setDateString(String dateString) { this.dateString = dateString; }
    public String getMoodEmoji() { return moodEmoji; }
    public void setMoodEmoji(String moodEmoji) { this.moodEmoji = moodEmoji; }
    public int getEnergyLevel() { return energyLevel; }
    public void setEnergyLevel(int energyLevel) { this.energyLevel = energyLevel; }
    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
