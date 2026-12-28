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

import java.text.MessageFormat;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import com.vaadin.flow.i18n.DefaultI18NProvider;
import com.vaadin.flow.i18n.I18NProvider;
import dev.javai18n.core.AssociativeResourceBundleControl;

/**
 * A Vaadin {@link I18NProvider} that reads its translations with i18n-core, so that they can be JSON, XML,
 * properties or Java class bundles, in any mix.
 *
 * <p>It behaves like Vaadin's {@link DefaultI18NProvider}: it reads {@code vaadin-i18n/translations} unless given
 * another base name; a locale without a bundle of its own gets the base bundle, not the JVM's default locale; a
 * missing key is returned as {@code !fr: key}; and arguments are formatted with {@link MessageFormat}. Vaadin's
 * provider reads only properties files, with a control of its own, so it never sees the other formats.</p>
 *
 * <p>{@link #getResourceBundle(Locale)} returns the bundle itself, for typed entries such as arrays.</p>
 *
 * <p>To use it, register a subclass that names the application's locales, for example as a Spring bean or with the
 * {@code i18n.provider} property:</p>
 *
 * <pre>
 * public class AppI18NProvider extends AssociativeI18NProvider
 * {
 *     public AppI18NProvider()
 *     {
 *         super(List.of(Locale.ENGLISH, Locale.FRENCH));
 *     }
 * }
 * </pre>
 */
public class AssociativeI18NProvider implements I18NProvider
{
    /**
     * The base name Vaadin's own provider reads.
     */
    public static final String DEFAULT_BASE_NAME = DefaultI18NProvider.BUNDLE_PREFIX;

    private static final long serialVersionUID = 1L;

    private static final boolean ON_MODULE_PATH = AssociativeI18NProvider.class.getModule().isNamed();

    /**
     * i18n-core's control, without the JDK's fallback to the JVM's default locale.
     */
    private static final ResourceBundle.Control CONTROL = new AssociativeResourceBundleControl()
    {
        @Override
        public Locale getFallbackLocale(String baseName, Locale locale)
        {
            return null;
        }
    };

    /**
     * A control that lists a locale's candidates without falling back to the JVM's default locale.
     */
    private static final ResourceBundle.Control CANDIDATES =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_DEFAULT);

    private final String baseName;

    private final List<Locale> providedLocales;

    private final transient ClassLoader classLoader;

    /**
     * The class loader that {@link #isolatedLoader} was created for.
     */
    private transient ClassLoader isolatedFor;

    /**
     * A class loader that delegates to {@link #isolatedFor} and gives this provider its own entries in the JDK's
     * bundle cache, which is keyed by class loader but not by control.
     */
    private transient ClassLoader isolatedLoader;

    /**
     * Construct a provider for Vaadin's base name, {@code vaadin-i18n.translations}, that loads bundles with the
     * class loader of this class.
     *
     * @param providedLocales The locales the application supports, the default first.
     */
    public AssociativeI18NProvider(List<Locale> providedLocales)
    {
        this(DEFAULT_BASE_NAME, providedLocales, null);
    }

    /**
     * Construct a provider.
     *
     * @param baseName The base name of the translations.
     * @param providedLocales The locales the application supports, the default first.
     * @param classLoader The class loader to load bundles with, or null for the class loader of this class.
     * @throws NullPointerException if baseName or providedLocales is null.
     */
    public AssociativeI18NProvider(String baseName, List<Locale> providedLocales, ClassLoader classLoader)
    {
        if (null == baseName) throw new NullPointerException("baseName is null");
        this.baseName = baseName;
        this.providedLocales = Collections.unmodifiableList(List.copyOf(providedLocales));
        this.classLoader = classLoader;
    }

    @Override
    public List<Locale> getProvidedLocales()
    {
        return providedLocales;
    }

    @Override
    public String getTranslation(String key, Locale locale, Object... params)
    {
        if (null == key) return "";
        ResourceBundle bundle = getResourceBundle(locale);
        if (null == bundle) return key;
        String value;
        try
        {
            value = bundle.getString(key);
        }
        catch (MissingResourceException e)
        {
            return "!" + locale.getLanguage() + ": " + key;
        }
        return (params.length > 0) ? new MessageFormat(value, locale).format(params) : value;
    }

    /**
     * Return every string translation for a locale, including those its bundle inherits from the base bundle.
     * Typed entries are left out; read them with {@link #getResourceBundle(Locale)}.
     *
     * @param locale The locale.
     * @return The translations, keyed by key.
     */
    @Override
    public Map<String, String> getAllTranslations(Locale locale)
    {
        ResourceBundle bundle = getResourceBundle(locale);
        if (null == bundle) return Map.of();
        Map<String, String> translations = new LinkedHashMap<>();
        for (String key : bundle.keySet())
        {
            if (bundle.getObject(key) instanceof String value) translations.put(key, value);
        }
        return translations;
    }

    /**
     * Return the translations bundle for a locale, for typed entries.
     *
     * @param locale The locale.
     * @return The bundle, or null if there is none.
     */
    public ResourceBundle getResourceBundle(Locale locale)
    {
        try
        {
            if (ON_MODULE_PATH)
            {
                // A named module can't pass a control, so the JDK falls back to the JVM's default locale. A bundle
                // that isn't one of the locale's candidates came from that fallback; use the base bundle instead.
                ResourceBundle bundle = ResourceBundle.getBundle(baseName, locale);
                if (!CANDIDATES.getCandidateLocales(baseName, locale).contains(bundle.getLocale()))
                {
                    return ResourceBundle.getBundle(baseName, Locale.ROOT);
                }
                return bundle;
            }
            return ResourceBundle.getBundle(baseName, locale, isolatedLoader(), CONTROL);
        }
        catch (MissingResourceException e)
        {
            return null;
        }
    }

    private synchronized ClassLoader isolatedLoader()
    {
        ClassLoader loader = (null != classLoader) ? classLoader : AssociativeI18NProvider.class.getClassLoader();
        if (loader != isolatedFor)
        {
            isolatedLoader = new DelegatingClassLoader(loader);
            isolatedFor = loader;
        }
        return isolatedLoader;
    }
}
