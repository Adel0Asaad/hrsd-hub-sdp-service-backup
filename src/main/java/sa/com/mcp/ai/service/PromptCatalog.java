package sa.com.mcp.ai.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

/**
 * In-memory catalog of persona system-prompt templates.
 *
 * <p>Reads {@code chat-prompts.yaml} from the classpath at startup,
 * validates its structure, and exposes {@link #resolve(String)} to map a
 * coarse-grained persona role (e.g. {@code DISABILITY}, {@code ELDERLY},
 * {@code GENERAL}) to a fully-rendered template. Unknown or missing roles
 * fall back to the configured {@code default-role}.
 *
 * <p>The catalog lives in sdp-service — not in the ai-gateway — so prompt
 * policy is owned by the backend alongside the data that drives it
 * (user profile, assigned services, tool allowlist). The gateway stays
 * a pure orchestrator.
 *
 * <p>File format (validated at startup — misconfiguration fails fast):
 * <pre>
 * chat-prompts:
 *   default-role: GENERAL
 *   templates:
 *     GENERAL:
 *       persona: "HRSD Assistant"
 *       version: 3
 *       language: ar
 *       template: |
 *         You are "HRSD Assistant" ...
 * </pre>
 */
@Component
public class PromptCatalog {

    /** Immutable entry for a single persona. */
    public record PromptTemplate(
            String role,
            String persona,
            int version,
            String language,
            String template
    ) {}

    private final Map<String, PromptTemplate> templates;
    private final String defaultRole;

    public PromptCatalog(
            ResourceLoader resourceLoader,
            @Value("${chat-prompts.path:classpath:chat-prompts.yaml}") String path
    ) {
        Objects.requireNonNull(resourceLoader, "resourceLoader");
        Resource resource = resourceLoader.getResource(path);
        if (!resource.exists()) {
            throw new IllegalStateException(
                    "PromptCatalog: resource not found at '" + path + "'.");
        }

        Map<String, Object> root;
        try (InputStream in = resource.getInputStream()) {
            Object parsed = new Yaml().load(in);
            if (!(parsed instanceof Map<?, ?> m)) {
                throw new IllegalStateException(
                        "PromptCatalog: '" + path + "' must be a YAML mapping.");
            }
            root = asStringMap(m, "<root>");
        } catch (IOException e) {
            throw new IllegalStateException(
                    "PromptCatalog: failed to read '" + path + "': " + e.getMessage(), e);
        }

        Map<String, Object> section = asStringMap(
                expect(root, "chat-prompts", Map.class, "<root>"),
                "chat-prompts"
        );

        this.defaultRole = expect(section, "default-role", String.class, "chat-prompts").trim();
        if (this.defaultRole.isEmpty()) {
            throw new IllegalStateException(
                    "PromptCatalog: 'chat-prompts.default-role' must be a non-empty string.");
        }

        Map<String, Object> templatesRaw = asStringMap(
                expect(section, "templates", Map.class, "chat-prompts"),
                "chat-prompts.templates"
        );

        Map<String, PromptTemplate> parsedTemplates = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : templatesRaw.entrySet()) {
            String role = entry.getKey();
            if (!(entry.getValue() instanceof Map<?, ?> entryMap)) {
                throw new IllegalStateException(
                        "PromptCatalog: template '" + role + "' must be a mapping.");
            }
            Map<String, Object> tpl = asStringMap(entryMap, "chat-prompts.templates." + role);

            String persona = expect(tpl, "persona", String.class, "template " + role).trim();
            Number versionNum = expect(tpl, "version", Number.class, "template " + role);
            String template = expect(tpl, "template", String.class, "template " + role);

            Object lang = tpl.get("language");
            String language = lang == null ? null : lang.toString();

            if (persona.isEmpty() || template.isBlank()) {
                throw new IllegalStateException(
                        "PromptCatalog: template '" + role
                                + "' must have non-empty 'persona' and 'template'.");
            }

            parsedTemplates.put(role, new PromptTemplate(
                    role, persona, versionNum.intValue(), language, template
            ));
        }

        if (!parsedTemplates.containsKey(this.defaultRole)) {
            throw new IllegalStateException(
                    "PromptCatalog: default-role '" + this.defaultRole
                            + "' has no matching template. Available: "
                            + String.join(", ", parsedTemplates.keySet()));
        }

        this.templates = Collections.unmodifiableMap(parsedTemplates);
    }

    /** Resolves a role to its template. Unknown roles fall back to the default. */
    public PromptTemplate resolve(String role) {
        if (role == null || role.isBlank()) {
            return templates.get(defaultRole);
        }
        PromptTemplate t = templates.get(role.trim());
        return t != null ? t : templates.get(defaultRole);
    }

    /** Snapshot of the role keys known to the catalog. Useful for diagnostics. */
    public java.util.Set<String> knownRoles() {
        return templates.keySet();
    }

    public String defaultRole() {
        return defaultRole;
    }

    /* ------------------------------------------------------------------ */
    /*  Internal helpers — strict, typed YAML access                       */
    /* ------------------------------------------------------------------ */

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asStringMap(Map<?, ?> raw, String where) {
        for (Object k : raw.keySet()) {
            if (!(k instanceof String)) {
                throw new IllegalStateException(
                        "PromptCatalog: non-string key in '" + where + "': " + k);
            }
        }
        return (Map<String, Object>) raw;
    }

    private static <T> T expect(Map<String, Object> map, String key, Class<T> type, String where) {
        Object value = map.get(key);
        if (value == null) {
            throw new IllegalStateException(
                    "PromptCatalog: missing '" + key + "' in " + where + ".");
        }
        if (!type.isInstance(value)) {
            throw new IllegalStateException(
                    "PromptCatalog: '" + key + "' in " + where
                            + "' must be " + type.getSimpleName()
                            + ", got " + value.getClass().getSimpleName() + ".");
        }
        return type.cast(value);
    }
}
