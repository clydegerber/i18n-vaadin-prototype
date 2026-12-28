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

import java.io.Serializable;
import dev.javai18n.core.Localizable.LocaleEventListener;

/**
 * A {@link LocaleEventListener} that is serializable, so that a lambda written for it is too, and a Vaadin UI that
 * contains it can be serialized with its session. {@link LocalizableComposite#addLocaleEventListener} takes one,
 * so a lambda passed to it needs no cast.
 */
@FunctionalInterface
public interface SerializableLocaleEventListener extends LocaleEventListener, Serializable
{
}
