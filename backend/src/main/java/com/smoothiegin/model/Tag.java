package com.smoothiegin.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "tags")
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String slug;

    @Column(nullable = false, length = 80)
    private String label;

    @Column(nullable = false, length = 20)
    private TagKind kind;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder = 1000;

    protected Tag() {
    }

    public Tag(String slug, String label, TagKind kind) {
        this.slug = slug;
        this.label = label;
        this.kind = kind;
    }

    public Long getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getLabel() {
        return label;
    }

    public TagKind getKind() {
        return kind;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
