package pl.zpo.muzeum.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Eksponat stojący na konkretnym postumencie (slot) w konkretnej sali.
 * Para (room_id, slot) jest unikalna – na jednym postumencie stoi jeden eksponat.
 */
@Entity
@Table(name = "exhibits",
        uniqueConstraints = @UniqueConstraint(columnNames = {"room_id", "slot"}))
public class Exhibit extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ExhibitCategory category;

    /** Rok powstania – może być nieznany. ("year" to słowo kluczowe SQL, stąd inna nazwa kolumny.) */
    @Column(name = "creation_year")
    private Integer year;

    /** Adres pliku .glb/.gltf, np. "/models/abc.glb" albo pełny URL. */
    @Column(length = 500)
    private String modelUrl;

    /** Numer postumentu w sali: 0 .. room.slotCount-1. */
    @Column(nullable = false)
    private int slot;

    /** Wiele eksponatów -> jedna sala (w tabeli kolumna room_id). */
    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    /** Wiele eksponatów -> jeden artysta (opcjonalnie). */
    @ManyToOne
    @JoinColumn(name = "artist_id")
    private Artist artist;

    protected Exhibit() {
    }

    public Exhibit(String name, String description, ExhibitCategory category, Integer year,
                   String modelUrl, int slot, Room room, Artist artist) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.year = year;
        this.modelUrl = modelUrl;
        this.slot = slot;
        this.room = room;
        this.artist = artist;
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

    public ExhibitCategory getCategory() {
        return category;
    }

    public void setCategory(ExhibitCategory category) {
        this.category = category;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getModelUrl() {
        return modelUrl;
    }

    public void setModelUrl(String modelUrl) {
        this.modelUrl = modelUrl;
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }
}
