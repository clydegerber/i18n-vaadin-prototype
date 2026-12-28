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

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Locale;
import com.vaadin.flow.component.UI;
import dev.javai18n.core.LocalizationSettings;
import dev.javai18n.vaadin.VaadinLocalizationSettings;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests serializing LocalizableComposites, alone and in a UI, as a session is serialized for replication. Each test
 * pins its locales.
 */
public class TestSerialization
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

    @SuppressWarnings("unchecked")
    private static <T> T roundTrip(T object) throws IOException, ClassNotFoundException
    {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes))
        {
            out.writeObject(object);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray())))
        {
            return (T) in.readObject();
        }
    }

    /**
     * Tests that a deserialized component keeps its locale and text, and that its lambda listener still updates
     * it, not the original.
     *
     * @throws Exception if serialization fails.
     */
    @Test
    public void testComponent() throws Exception
    {
        Greeting original = new Greeting();
        original.setBundleLocale(Locale.FRENCH);
        Greeting copy = roundTrip(original);
        assertEquals(Locale.FRENCH, copy.getBundleLocale());
        assertEquals("Bienvenue", copy.getText());
        copy.setBundleLocale(Locale.GERMAN);
        assertEquals("Willkommen", copy.getText());
        assertEquals("Bienvenue", original.getText());
    }

    /**
     * Tests that a component in a deserialized UI follows that UI's locale changes.
     *
     * @throws Exception if serialization fails.
     */
    @Test
    public void testUi() throws Exception
    {
        UI ui = new UI();
        ui.setLocale(Locale.FRENCH);
        UI.setCurrent(ui);
        ui.add(new Greeting());
        UI.setCurrent(null);
        UI copy = roundTrip(ui);
        Greeting greeting = (Greeting) copy.getChildren().findFirst().orElseThrow();
        assertEquals("Bienvenue", greeting.getText());
        copy.setLocale(Locale.GERMAN);
        assertEquals("Willkommen", greeting.getText());
    }
}
