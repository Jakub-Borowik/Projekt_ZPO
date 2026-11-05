package pl.zpo.muzeum.model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

/**
 * Wspólna klasa bazowa wszystkich encji – każda ma identyfikator.
 * @MappedSuperclass oznacza, że ta klasa nie ma własnej tabeli,
 * a jej pola są dziedziczone przez tabele klas pochodnych.
 */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public Long getId() {
        return id;
    }
}
