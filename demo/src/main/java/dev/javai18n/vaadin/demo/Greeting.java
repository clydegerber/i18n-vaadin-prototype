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

import com.vaadin.flow.component.html.Span;
import dev.javai18n.vaadin.LocalizableComposite;

/**
 * A component whose text comes from GreetingBundle and its translations, and follows its UI's locale.
 */
public class Greeting extends LocalizableComposite<Span>
{
    private static final long serialVersionUID = 1L;

    /**
     * Construct a Greeting in i18n-core's initial locale, which is the current UI's locale.
     */
    public Greeting()
    {
        addLocaleEventListener(event -> refresh());
        refresh();
    }

    private void refresh()
    {
        getContent().setText(getResourceBundle().getString("text"));
    }
}
