package com.example.wheredidiputit.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Index;

@Entity(
    tableName = "locations",
    foreignKeys = @ForeignKey(
        entity = Location.class,
        parentColumns = "id",
        childColumns = "parentId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("parentId")}
)
public class Location {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private String name;
    private String description;
    private String photoPath;
    private Long parentId;
    
    public Location() {
    }
    
    public Location(String name, String description, String photoPath, Long parentId) {
        this.name = name;
        this.description = description;
        this.photoPath = photoPath;
        this.parentId = parentId;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getPhotoPath() {
        return photoPath;
    }
    
    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }
    
    public Long getParentId() {
        return parentId;
    }
    
    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public boolean isRoot() {
        return parentId == null;
    }

}

