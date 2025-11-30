package com.dinef.toolsbackend.place;

import jakarta.persistence.*;

@Entity
@Table(name = "place_drawer")
public class PlaceDrawer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "image_url")
    private String imageUrl;

    private String tag;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cupboard_id", nullable = false)
    private PlaceCupboard cupboard;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }

    public PlaceCupboard getCupboard() { return cupboard; }
    public void setCupboard(PlaceCupboard cupboard) { this.cupboard = cupboard; }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
