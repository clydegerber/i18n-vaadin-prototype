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
import dev.javai18n.vaadin.AssociativeI18NProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * The application's translations, read with i18n-core. Vaadin uses the I18NProvider bean. With the no-bean
 * profile there is no bean, and Vaadin creates the class named in the vaadin.i18n.provider property instead.
 */
@Component
@Profile("!no-bean")
public class AppI18NProvider extends AssociativeI18NProvider
{
    private static final long serialVersionUID = 1L;

    /**
     * Construct the provider with the application's locales, English first.
     */
    public AppI18NProvider()
    {
        super(List.of(Locale.ENGLISH, Locale.FRENCH, Locale.GERMAN));
    }
}
