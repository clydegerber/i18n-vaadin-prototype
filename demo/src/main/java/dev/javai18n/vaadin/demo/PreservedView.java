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
import java.util.UUID;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PreserveOnRefresh;
import com.vaadin.flow.router.Route;

/**
 * A view that Vaadin keeps when the page is reloaded in the same browser tab, with a Greeting and an id that is
 * chosen when the view is created. A lang query parameter changes the UI's locale. After a session is restored
 * from disk, the same id shows that the deserialized view and its Greeting are the ones shown.
 */
@Route("preserved")
@PreserveOnRefresh
public class PreservedView extends VerticalLayout implements BeforeEnterObserver
{
    private static final long serialVersionUID = 1L;

    /**
     * Construct the view.
     */
    public PreservedView()
    {
        Span instance = new Span(UUID.randomUUID().toString());
        instance.setId("instance");
        Greeting greeting = new Greeting();
        greeting.setId("greeting");
        add(instance, greeting);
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
}
