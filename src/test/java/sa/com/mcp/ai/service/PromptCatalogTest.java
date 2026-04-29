package sa.com.mcp.ai.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.DefaultResourceLoader;

/**
 * Unit tests for {@link PromptCatalog}. Each test writes a tiny YAML
 * fixture to a {@link TempDir} and loads it through a
 * {@code DefaultResourceLoader} so we exercise the same code path as
 * production (classpath resources use the same Resource abstraction).
 */
class PromptCatalogTest {

    private static PromptCatalog load(Path yamlFile) {
        return new PromptCatalog(new DefaultResourceLoader(),
                "file:" + yamlFile.toAbsolutePath());
    }

    /* ------------------------------------------------------------------ */
    /*  Happy path                                                         */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("loads a well-formed file and exposes its templates")
    void loadsValidFile(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("prompts.yaml");
        Files.writeString(file, """
                chat-prompts:
                  default-role: GENERAL
                  templates:
                    GENERAL:
                      persona: "HRSD"
                      version: 1
                      language: en
                      template: "GEN body"
                    DISABILITY:
                      persona: "TAMKEEN"
                      version: 2
                      template: "DIS body"
                """);

        PromptCatalog cat = load(file);

        assertThat(cat.defaultRole()).isEqualTo("GENERAL");
        assertThat(cat.knownRoles()).containsExactlyInAnyOrder("GENERAL", "DISABILITY");

        PromptCatalog.PromptTemplate gen = cat.resolve("GENERAL");
        assertThat(gen.persona()).isEqualTo("HRSD");
        assertThat(gen.version()).isEqualTo(1);
        assertThat(gen.language()).isEqualTo("en");
        assertThat(gen.template()).isEqualTo("GEN body");

        PromptCatalog.PromptTemplate dis = cat.resolve("DISABILITY");
        assertThat(dis.persona()).isEqualTo("TAMKEEN");
        assertThat(dis.version()).isEqualTo(2);
        assertThat(dis.language()).isNull();
    }

    /* ------------------------------------------------------------------ */
    /*  Fallback semantics                                                 */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("unknown or blank role falls back to default-role")
    void fallsBackToDefault(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("prompts.yaml");
        Files.writeString(file, """
                chat-prompts:
                  default-role: GENERAL
                  templates:
                    GENERAL:
                      persona: "HRSD"
                      version: 1
                      template: "GEN body"
                """);

        PromptCatalog cat = load(file);

        assertThat(cat.resolve("UNKNOWN").role()).isEqualTo("GENERAL");
        assertThat(cat.resolve(null).role()).isEqualTo("GENERAL");
        assertThat(cat.resolve("   ").role()).isEqualTo("GENERAL");
    }

    @Test
    @DisplayName("trims surrounding whitespace on role lookup")
    void trimsRoleWhitespace(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("prompts.yaml");
        Files.writeString(file, """
                chat-prompts:
                  default-role: GENERAL
                  templates:
                    GENERAL:
                      persona: "HRSD"
                      version: 1
                      template: "GEN"
                    DISABILITY:
                      persona: "TAMKEEN"
                      version: 1
                      template: "DIS"
                """);

        PromptCatalog cat = load(file);

        assertThat(cat.resolve("  DISABILITY  ").template()).isEqualTo("DIS");
    }

    /* ------------------------------------------------------------------ */
    /*  Validation failures                                                */
    /* ------------------------------------------------------------------ */

    @Test
    @DisplayName("fails fast if the resource is missing")
    void missingFile(@TempDir Path tmp) {
        Path missing = tmp.resolve("does-not-exist.yaml");
        assertThatThrownBy(() -> load(missing))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not found");
    }

    @Test
    @DisplayName("fails fast when top-level 'chat-prompts' key is absent")
    void missingRoot(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("prompts.yaml");
        Files.writeString(file, "some-other-root: {}\n");
        assertThatThrownBy(() -> load(file))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("chat-prompts");
    }

    @Test
    @DisplayName("fails fast when default-role has no matching template")
    void defaultRoleMismatch(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("prompts.yaml");
        Files.writeString(file, """
                chat-prompts:
                  default-role: MISSING
                  templates:
                    GENERAL:
                      persona: "HRSD"
                      version: 1
                      template: "GEN"
                """);
        assertThatThrownBy(() -> load(file))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("default-role 'MISSING'");
    }

    @Test
    @DisplayName("fails fast on missing required fields in a template")
    void missingTemplateFields(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("prompts.yaml");
        Files.writeString(file, """
                chat-prompts:
                  default-role: GENERAL
                  templates:
                    GENERAL:
                      persona: "HRSD"
                      version: 1
                      # template missing
                """);
        assertThatThrownBy(() -> load(file))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("template");
    }

    @Test
    @DisplayName("fails fast on empty template body")
    void blankTemplateBody(@TempDir Path tmp) throws Exception {
        Path file = tmp.resolve("prompts.yaml");
        Files.writeString(file, """
                chat-prompts:
                  default-role: GENERAL
                  templates:
                    GENERAL:
                      persona: "HRSD"
                      version: 1
                      template: "   "
                """);
        assertThatThrownBy(() -> load(file))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("non-empty");
    }

    @Test
    @DisplayName("production chat-prompts.yaml on the classpath loads cleanly")
    void productionFileLoads() {
        // This exercises the exact file shipped in src/main/resources —
        // catches drift between the catalog and the real fixture.
        PromptCatalog cat = new PromptCatalog(
                new DefaultResourceLoader(),
                "classpath:chat-prompts.yaml"
        );
        assertThat(cat.knownRoles())
                .contains("GENERAL", "DISABILITY", "ELDERLY");
        assertThat(cat.resolve("GENERAL").template()).isNotBlank();
    }
}
