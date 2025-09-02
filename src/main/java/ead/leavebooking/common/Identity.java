package ead.leavebooking.common;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.io.Serializable;
import java.util.Objects;

/** Single-string identity value object, JPA-embeddable for @EmbeddedId use. */
@Embeddable
@Getter
@ToString
public class Identity extends ValueObject implements Serializable {

    @Column(name = "id", nullable = false, updatable = false, length = 64)
    private String id;

    protected Identity() { /* for JPA */ }

    public Identity(String id) {
        this.setId(id);
    }

    private void setId(String id) {
        assertArgumentNotBlank(id, "Identity id must not be blank.");
        this.id = id;
    }

    public String getId() { return id; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Identity that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override public int hashCode() { return Objects.hash(id); }

}
