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

package com.example;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.concurrent.Callable;
import com.vaadin.flow.component.UI;
import dev.javai18n.core.GetResourceBundleRegistrar;
import dev.javai18n.vaadin.AssociativeI18NProvider;
import dev.javai18n.vaadin.VaadinLocalizationSettings;

/**
 * Checks the prototype on the module path. Run it on a JVM whose default locale is German. Exits with status 1 if
 * a check fails.
 */
public final class ModulePathTest
{
    private static final Locale JAPANESE = Locale.forLanguageTag("ja");

    private static int failures = 0;

    private ModulePathTest()
    {
    }

    private static void check(String label, String expected, Callable<Object> call)
    {
        String actual;
        try
        {
            actual = String.valueOf(call.call());
        }
        catch (Throwable t)
        {
            actual = t.getClass().getSimpleName() + ": " + t.getMessage();
        }
        boolean ok = expected.equals(actual);
        if (!ok)
        {
            failures++;
        }
        System.out.println((ok ? "ok   " : "FAIL ") + label + ": " + actual + (ok ? "" : "  (expected " + expected + ")"));
    }

    private static UI ui(Locale locale)
    {
        UI ui = new UI();
        ui.setLocale(locale);
        UI.setCurrent(ui);
        return ui;
    }

    private static Object roundTrip(Object object) throws Exception
    {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes))
        {
            out.writeObject(object);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray())))
        {
            return in.readObject();
        }
    }

    /**
     * Run the checks.
     *
     * @param args Not used.
     */
    public static void main(String[] args)
    {
        GetResourceBundleRegistrar.registerGetResourceBundleCallback(
                (String baseName, Locale locale) -> ResourceBundle.getBundle(baseName, locale));
        VaadinLocalizationSettings.install();
        AssociativeI18NProvider provider = new AssociativeI18NProvider("com.example.translations",
                List.of(Locale.ENGLISH, Locale.FRENCH, Locale.GERMAN), null);
        check("module", "true", () -> AssociativeI18NProvider.class.getModule().isNamed());
        check("JSON base translation", "Hello, Ada!", () -> provider.getTranslation("greeting", Locale.ROOT, "Ada"));
        check("XML translation", "Bonjour, Ada !", () -> provider.getTranslation("greeting", Locale.FRENCH, "Ada"));
        check("properties translation", "Hallo, Ada!", () -> provider.getTranslation("greeting", Locale.GERMAN, "Ada"));
        check("no translation falls back to the base, not the JVM's locale", "Hello, Ada!",
                () -> provider.getTranslation("greeting", JAPANESE, "Ada"));
        check("component starts in the UI's locale", "Bienvenue", () ->
        {
            ui(Locale.FRENCH);
            return new Greeting().getText();
        });
        check("component follows the UI", "Willkommen", () ->
        {
            UI ui = ui(Locale.FRENCH);
            Greeting greeting = new Greeting();
            ui.add(greeting);
            ui.setLocale(Locale.GERMAN);
            return greeting.getText();
        });
        check("component falls back to the base, not the JVM's locale", "Welcome", () ->
        {
            UI ui = ui(Locale.FRENCH);
            Greeting greeting = new Greeting();
            ui.add(greeting);
            ui.setLocale(JAPANESE);
            return greeting.getText();
        });
        check("deserialized UI", "Bienvenue Willkommen", () ->
        {
            UI ui = ui(Locale.FRENCH);
            ui.add(new Greeting());
            UI.setCurrent(null);
            UI copy = (UI) roundTrip(ui);
            Greeting greeting = (Greeting) copy.getChildren().findFirst().orElseThrow();
            String before = greeting.getText();
            copy.setLocale(Locale.GERMAN);
            return before + " " + greeting.getText();
        });
        System.out.println(failures == 0 ? "All checks passed." : failures + " check(s) failed.");
        System.exit(failures == 0 ? 0 : 1);
    }
}
