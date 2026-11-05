package pl.zpo.muzeum.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Sala muzeum. Każda sala ma stałą liczbę postumentów (slotCount),
 * na których frontend ustawia modele 3D eksponatów.
 */
@Entity
@Table(name = "rooms")
public class Room extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private int slotCount;

    /** Konstruktor bez argumentów jest wymagany przez JPA. */
    protected Room() {
    }

    public Room(String name, String description, int slotCount) {
        this.name = name;
        this.description = description;
        this.slotCount = slotCount;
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

    public int getSlotCount() {
        return slotCount;
    }

    public void setSlotCount(int slotCount) {
        this.slotCount = slotCount;
    }
}
