package sa.com.mcp.ai.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Beneficiary entity.
 *
 * <p>The {@code role} field is a coarse-grained persona classifier
 * (e.g. {@code DISABILITY}, {@code ELDERLY}, {@code GENERAL}). It is the
 * only signal the ai-gateway uses to select a system prompt template —
 * prompt text itself is NOT stored here. System prompts are gateway-owned
 * policy and live in {@code ai-gateway/prompts.yaml}.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    private String id;

    private String name;

    private boolean disabled;

    /**
     * Coarse-grained persona role. Drives gateway-side prompt selection.
     * Must match a key in {@code ai-gateway/prompts.yaml}.
     */
    @Column(name = "role", length = 32, nullable = false)
    private String role;

    protected User() {
    }

    public User(String id, String name, boolean disabled, String role) {
        this.id = id;
        this.name = name;
        this.disabled = disabled;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isDisabled() {
        return disabled;
    }

    public String getRole() {
        return role;
    }
}
