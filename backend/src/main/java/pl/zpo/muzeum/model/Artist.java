package pl.zpo.muzeum.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Twórca eksponatu. */
@Entity
@Table(name = "artists")
public class Artist extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 2000)
    private String bio;

    protected Artist() {
    }

    public Artist(String name, String bio) {
        this.name = name;
        this.bio = bio;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}
