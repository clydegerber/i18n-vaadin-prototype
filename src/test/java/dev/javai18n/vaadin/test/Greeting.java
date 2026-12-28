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

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Tag;
import dev.javai18n.vaadin.LocalizableComposite;

/**
 * A component whose text comes from GreetingBundle and its translations, and follows its UI's locale.
 */
public class Greeting extends LocalizableComposite<Greeting.Text>
{
    private static final long serialVersionUID = 1L;

    /**
     * A span element whose text the greeting sets.
     */
    @Tag("span")
    public static class Text extends Component
    {
        private static final long serialVersionUID = 1L;

        /**
         * Construct a Text.
         */
        public Text()
        {
        }
    }

    /**
     * Construct a Greeting in i18n-core's initial locale.
     */
    public Greeting()
    {
        addLocaleEventListener(event -> refresh());
        refresh();
    }

    /**
     * Return the text shown.
     *
     * @return The text.
     */
    public String getText()
    {
        return getContent().getElement().getText();
    }

    private void refresh()
    {
        getContent().getElement().setText(getResourceBundle().getString("text"));
    }
}
