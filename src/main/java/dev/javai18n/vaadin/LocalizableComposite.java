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
import java.util.ResourceBundle;
import dev.javai18n.core.GetResourceBundleRegistrar;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.i18n.LocaleChangeEvent;
import com.vaadin.flow.i18n.LocaleChangeObserver;
import dev.javai18n.core.Localizable;
import dev.javai18n.core.LocalizationDelegate;

/**
 * A Vaadin {@link Composite} that is also an i18n-core {@link Localizable}, and follows its UI's locale.
 *
 * <p>Vaadin notifies every attached component that implements {@link LocaleChangeObserver} when the UI's locale
 * changes, and when the component is attached. This class passes the new locale to {@link #setBundleLocale}, so its
 * bundle chain follows the UI and its {@code LocaleEventListener}s are told. A subclass registers a listener that
 * updates its content, and gets its own bundle, named after the class, with bundle inheritance from its
 * superclasses.</p>
 *
 * <p>On the module path, i18n-core looks up bundles for each class in the hierarchy through a callback registered for
 * the class's module. This class registers the callback for its own module, which has no bundles, so that the
 * lookup for it finds none and moves on, as on the class path.</p>
 *
 * <p>It is serializable, with its locale and listeners, so that a UI that contains it can be serialized with its
 * session, as for session replication. A lambda passed to {@link #addLocaleEventListener} is serializable, because
 * the overload that takes a {@link SerializableLocaleEventListener} is chosen for it.</p>
 *
 * @param <T> The type of the composite's content.
 */
public abstract class LocalizableComposite<T extends Component> extends Composite<T>
        implements Localizable, LocaleChangeObserver
{
    private static final long serialVersionUID = 1L;

    static
    {
        GetResourceBundleRegistrar.registerGetResourceBundleCallback(
                (String baseName, Locale locale) -> ResourceBundle.getBundle(baseName, locale));
    }

    /**
     * The delegate that implements Localizable. It starts in i18n-core's initial locale, which is the current UI's
     * locale when {@link VaadinLocalizationSettings} is installed.
     */
    private final LocalizationDelegate delegate = new LocalizationDelegate(this);

    /**
     * Construct a LocalizableComposite.
     */
    protected LocalizableComposite()
    {
    }

    /**
     * Follow the UI's new locale.
     *
     * @param event The locale change event.
     */
    @Override
    public void localeChange(LocaleChangeEvent event)
    {
        if (!event.getLocale().equals(getBundleLocale()))
        {
            setBundleLocale(event.getLocale());
        }
    }

    @Override
    public Locale getBundleLocale()
    {
        return delegate.getBundleLocale();
    }

    @Override
    public void setBundleLocale(Locale locale)
    {
        delegate.setBundleLocale(locale);
    }

    @Override
    public Locale[] getAvailableLocales()
    {
        return delegate.getAvailableLocales();
    }

    @Override
    public ResourceBundle getResourceBundle()
    {
        return delegate.getResourceBundle();
    }

    @Override
    public void addLocaleEventListener(LocaleEventListener listener)
    {
        delegate.addLocaleEventListener(listener);
    }

    /**
     * Register a serializable listener. A lambda passed to {@code addLocaleEventListener} binds to this overload,
     * so it is serializable without a cast.
     *
     * @param listener The listener to notify when the locale changes.
     */
    public void addLocaleEventListener(SerializableLocaleEventListener listener)
    {
        delegate.addLocaleEventListener(listener);
    }

    @Override
    public void removeLocaleEventListener(LocaleEventListener listener)
    {
        delegate.removeLocaleEventListener(listener);
    }
}
