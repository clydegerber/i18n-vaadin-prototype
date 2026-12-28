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

package dev.javai18n.vaadin.demo;

import java.util.List;
import java.util.Locale;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.i18n.LocaleChangeEvent;
import com.vaadin.flow.i18n.LocaleChangeObserver;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinService;

/**
 * Shows a translation from the I18NProvider, a Localizable component, and the locale the component was created in.
 * A lang query parameter changes the UI's locale.
 */
@Route("")
public class MainView extends VerticalLayout implements BeforeEnterObserver, LocaleChangeObserver
{
    private static final long serialVersionUID = 1L;

    private final Span translation = new Span();

    /**
     * Construct the view.
     */
    public MainView()
    {
        translation.setId("translation");
        Greeting greeting = new Greeting();
        greeting.setId("greeting");
        Span created = new Span("created in " + greeting.getBundleLocale().toLanguageTag());
        created.setId("created");
        VaadinService service = VaadinService.getCurrent();
        Span provider = new Span(service.getInstantiator().getI18NProvider().getClass().getName()
                + " / " + service.getDeploymentConfiguration().getStringProperty("i18n.provider", "(not set)"));
        provider.setId("provider");
        add(translation, greeting, created, provider);
    }

    /**
     * Set the UI's locale from the lang query parameter, if there is one.
     *
     * @param event The navigation event.
     */
    @Override
    public void beforeEnter(BeforeEnterEvent event)
    {
        List<String> lang = event.getLocation().getQueryParameters().getParameters().get("lang");
        if (null != lang && !lang.isEmpty())
        {
            event.getUI().setLocale(Locale.forLanguageTag(lang.get(0)));
        }
    }

    /**
     * Show the translation in the UI's new locale.
     *
     * @param event The locale change event.
     */
    @Override
    public void localeChange(LocaleChangeEvent event)
    {
        translation.setText(getTranslation("greeting", "Ada"));
    }
}
