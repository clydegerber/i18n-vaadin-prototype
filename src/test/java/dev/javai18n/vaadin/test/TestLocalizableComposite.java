/*
 * Copyright 2026 Clyde Gerber
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.javai18n.vaadin.test;

import java.util.Locale;
import com.vaadin.flow.component.UI;
import dev.javai18n.core.LocalizationSettings;
import dev.javai18n.vaadin.VaadinLocalizationSettings;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests LocalizableComposite and VaadinLocalizationSettings with UIs that have no session, which is enough for
 * Vaadin to deliver locale changes. Each test pins its locales.
 */
public class TestLocalizableComposite
{
    /**
     * Install the settings, as Vaadin does when its service starts.
     */
    @BeforeEach
    public void setUp()
    {
        VaadinLocalizationSettings.install();
    }

    /**
     * Clear the current UI and restore i18n-core's defaults.
     */
    @AfterEach
    public void tearDown()
    {
        UI.setCurrent(null);
        LocalizationSettings.restoreDefaults();
    }

    private static UI ui(Locale locale)
    {
        UI ui = new UI();
        ui.setLocale(locale);
        return ui;
    }

    /**
     * Tests that a component created in a UI's thread starts in the UI's locale.
     */
    @Test
    public void testStartsInUiLocale()
    {
        UI.setCurrent(ui(Locale.FRENCH));
        Greeting greeting = new Greeting();
        assertEquals(Locale.FRENCH, greeting.getBundleLocale());
        assertEquals("Bienvenue", greeting.getText());
    }

    /**
     * Tests that an attached component follows the UI's locale changes, and falls back to the base bundle rather
     * than the JVM's default locale.
     */
    @Test
    public void testFollowsUiLocale()
    {
        UI ui = ui(Locale.FRENCH);
        UI.setCurrent(ui);
        Greeting greeting = new Greeting();
        ui.add(greeting);
        ui.setLocale(Locale.GERMAN);
        assertEquals("Willkommen", greeting.getText());
        Locale saved = Locale.getDefault();
        Locale.setDefault(Locale.FRENCH);
        try
        {
            ui.setLocale(Locale.forLanguageTag("ja"));
            assertEquals("Welcome", greeting.getText());
        }
        finally
        {
            Locale.setDefault(saved);
        }
    }

    /**
     * Tests that a component takes the locale of the UI it is attached to, and stops following a UI it is removed
     * from.
     */
    @Test
    public void testAttachAndDetach()
    {
        UI.setCurrent(ui(Locale.FRENCH));
        Greeting greeting = new Greeting();
        UI german = ui(Locale.GERMAN);
        german.add(greeting);
        assertEquals("Willkommen", greeting.getText());
        german.remove(greeting);
        german.setLocale(Locale.FRENCH);
        assertEquals("Willkommen", greeting.getText());
    }

    /**
     * Tests that outside a UI's thread a component starts in the JVM's default locale.
     */
    @Test
    public void testOutsideUi()
    {
        Locale saved = Locale.getDefault();
        Locale.setDefault(Locale.GERMAN);
        try
        {
            assertEquals(Locale.GERMAN, new Greeting().getBundleLocale());
        }
        finally
        {
            Locale.setDefault(saved);
        }
    }
}
