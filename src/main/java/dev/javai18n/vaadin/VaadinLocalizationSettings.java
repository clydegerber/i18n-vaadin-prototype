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

package dev.javai18n.vaadin;

import java.util.Locale;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import dev.javai18n.core.LocalizationSettings;

/**
 * Starts each new {@code Localizable} in the locale of the current Vaadin UI, and makes its bundles fall back to the
 * base bundle, as Vaadin's translations do, rather than to the JVM's default locale.
 *
 * <p>Vaadin finds this class through {@code META-INF/services/com.vaadin.flow.server.VaadinServiceInitListener}
 * and calls it when its service starts. It restores i18n-core's defaults when the service is destroyed. Outside a
 * UI's thread, such as in a background task, a new {@code Localizable} starts in the JVM's default locale; give it
 * the UI's locale instead, which the task can read from {@code ui.getLocale()} before it starts.</p>
 */
public class VaadinLocalizationSettings implements VaadinServiceInitListener
{
    private static final long serialVersionUID = 1L;

    /**
     * Install the settings when Vaadin's service starts, and restore the defaults when it is destroyed.
     *
     * @param event The service initialization event.
     */
    @Override
    public void serviceInit(ServiceInitEvent event)
    {
        install();
        event.getSource().addServiceDestroyListener(destroyEvent -> LocalizationSettings.restoreDefaults());
    }

    /**
     * Set i18n-core's initial locale source to the current UI's locale, and its fallback locale to the base bundle.
     */
    public static void install()
    {
        LocalizationSettings.setInitialLocaleSource(VaadinLocalizationSettings::currentLocale);
        LocalizationSettings.setFallbackLocaleSource(() -> Locale.ROOT);
    }

    /**
     * Return the current UI's locale.
     *
     * @return The locale, or null outside a UI's thread, which i18n-core treats as the JVM's default locale.
     */
    private static Locale currentLocale()
    {
        UI ui = UI.getCurrent();
        return (null != ui) ? ui.getLocale() : null;
    }
}
