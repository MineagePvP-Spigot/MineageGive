package de.luzifer.givecommand;

import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public final class ReloadTest {
    private Messages read(String source) throws Exception {
        YamlConfiguration defaults = new YamlConfiguration();
        defaults.load(new InputStreamReader(getClass().getResourceAsStream("/config.yml"), StandardCharsets.UTF_8));
        return Messages.load(new StringReader(source), defaults);
    }

    @Test(expected=InvalidConfigurationException.class)
    public void duplicateReload() throws Exception {
        read("messages:\n  Reload: 'first'\n  Reload: 'second'\n");
    }

    @Test(expected=InvalidConfigurationException.class)
    public void duplicateSection() throws Exception {
        read("messages: {Prefix: 'p'}\nmessages: {Reload: 'other'}\n");
    }

    @Test(expected=InvalidConfigurationException.class)
    public void nullIsNotAnEmptyString() throws Exception {
        read("messages:\n  Reload:\n");
    }

    @Test public void mergesAndDottedPathsRemainSupported() throws Exception {
        assertEquals("Done", read("messages.Prefix: ''\nmessages.Reload: Done\n").reload);
        assertEquals("Done", read("base: &base {Prefix: '', Reload: First}\nmessages: {<<: *base, Reload: Done}").reload);
    }

    @Test public void normalizedSpacing() throws Exception {
        assertEquals("[Give] Ready", read("messages: {Prefix: '[Give]', Reload: '[Give]\t Ready'}").reload);
        assertEquals("[Give]", read("messages: {Prefix: '[Give]', Reload: '[Give]'}").reload);
        assertEquals("[Give] Done", read("messages: {Prefix: '[Give]', Reload: '[Give] Done'}").reload);
    }
}
