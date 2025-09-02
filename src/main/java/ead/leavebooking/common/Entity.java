package ead.leavebooking.common;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.MappedSuperclass;
import java.util.Objects;

/** Base class for entities: uses Identity as @EmbeddedId and equality by class + id. */
@MappedSuperclass
public abstract class Entity extends AssertionConcern {

    @EmbeddedId
    protected Identity identity;

    protected Entity() { /* for JPA */ }

    protected Entity(Identity identity) {
        this.setIdentity(identity);
    }

    public Identity identity() { return identity; }

    protected void setIdentity(Identity identity) {
        assertArgumentNotNull(identity, "Entity identity must not be null.");
        this.identity = identity;
    }

    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || this.getClass() != other.getClass()) return false;
        Entity that = (Entity) other;
        return Objects.equals(this.identity, that.identity);
    }

    @Override public int hashCode() {
        return Objects.hash(this.getClass(), identity);
    }
}
