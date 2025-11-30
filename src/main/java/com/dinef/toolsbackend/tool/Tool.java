package com.dinef.toolsbackend.tool;

import com.dinef.toolsbackend.place.*;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "tool")
public class Tool {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tool_name", nullable = false)
    private String toolName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "building_id")
    private PlaceBuilding building;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id")
    private PlaceRoom room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cupboard_id")
    private PlaceCupboard cupboard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drawer_id")
    private PlaceDrawer drawer;

    @Column(name = "tag")
    private String tag;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getToolName() {
        return toolName;
    }

    public void setToolName(String toolName) {
        this.toolName = toolName;
    }

    public PlaceBuilding getBuilding() {
        return building;
    }

    public void setBuilding(PlaceBuilding building) {
        this.building = building;
    }

    public PlaceRoom getRoom() {
        return room;
    }

    public void setRoom(PlaceRoom room) {
        this.room = room;
    }

    public PlaceCupboard getCupboard() {
        return cupboard;
    }

    public void setCupboard(PlaceCupboard cupboard) {
        this.cupboard = cupboard;
    }

    public PlaceDrawer getDrawer() {
        return drawer;
    }

    public void setDrawer(PlaceDrawer drawer) {
        this.drawer = drawer;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
