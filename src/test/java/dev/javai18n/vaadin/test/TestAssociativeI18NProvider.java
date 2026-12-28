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

import java.util.List;
import java.util.Locale;
import java.util.Map;
import com.vaadin.flow.i18n.DefaultI18NProvider;
import dev.javai18n.vaadin.AssociativeI18NProvider;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/**
 * Tests AssociativeI18NProvider. Each test pins its locale.
 */
public class TestAssociativeI18NProvider
{
    private static final Locale JAPANESE = Locale.forLanguageTag("ja");

    private final AssociativeI18NProvider provider = new AssociativeI18NProvider(List.of(Locale.ENGLISH, Locale.FRENCH));

    /**
     * Tests the JSON base bundle, an XML translation and a properties translation, with an argument.
     */
    @Test
    public void testFormats()
    {
        assertEquals("Hello, Ada!", provider.getTranslation("greeting", Locale.ROOT, "Ada"));
        assertEquals("Bonjour, Ada !", provider.getTranslation("greeting", Locale.FRENCH, "Ada"));
        assertEquals("Hallo, Ada!", provider.getTranslation("greeting", Locale.GERMAN, "Ada"));
        assertEquals("Goodbye.", provider.getTranslation("farewell", Locale.FRENCH));
    }

    /**
     * Tests that a locale without a bundle gets the base bundle, not the JVM's default locale, as with Vaadin's
     * own provider.
     */
    @Test
    public void testNoFallbackToJvmLocale()
    {
        Locale saved = Locale.getDefault();
        Locale.setDefault(Locale.FRENCH);
        try
        {
            assertEquals("Hello, Ada!", provider.getTranslation("greeting", JAPANESE, "Ada"));
        }
        finally
        {
            Locale.setDefault(saved);
        }
    }

    /**
     * Tests the results Vaadin's own provider gives for a null key, a missing key and a missing bundle.
     */
    @Test
    public void testMissingTranslations()
    {
        assertEquals("", provider.getTranslation((String) null, Locale.FRENCH));
        assertEquals("!fr: nosuch", provider.getTranslation("nosuch", Locale.FRENCH));
        AssociativeI18NProvider missing = new AssociativeI18NProvider("nosuch.translations", List.of(Locale.FRENCH), null);
        assertEquals("greeting", missing.getTranslation("greeting", Locale.FRENCH));
    }

    /**
     * Tests that every string translation is returned, including inherited ones, and that typed entries are left
     * out of it but can be read from the bundle.
     */
    @Test
    public void testAllTranslationsAndTypedEntries()
    {
        assertEquals(Map.of("greeting", "Bonjour, {0} !", "farewell", "Goodbye."),
                provider.getAllTranslations(Locale.FRENCH));
        assertArrayEquals(new String[] { "Small", "Medium", "Large" },
                (String[]) provider.getResourceBundle(Locale.FRENCH).getObject("sizes"));
        assertEquals(List.of(Locale.ENGLISH, Locale.FRENCH), provider.getProvidedLocales());
    }

    /**
     * Tests that Vaadin's own provider finds only the properties translation, which is why this one exists.
     */
    @Test
    public void testVaadinProviderMissesJsonAndXml()
    {
        DefaultI18NProvider vaadin = new DefaultI18NProvider(List.of(Locale.FRENCH, Locale.GERMAN));
        assertEquals("greeting", vaadin.getTranslation("greeting", Locale.FRENCH, "Ada"));
        assertEquals("Hallo, Ada!", vaadin.getTranslation("greeting", Locale.GERMAN, "Ada"));
    }
}
