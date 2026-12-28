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

/**
 * A class loader with no classes or resources of its own. The default parent-first delegation sends every class
 * and resource request to the parent. Loading bundles through one gives the caller its own entries in the JDK's
 * bundle cache, which is keyed by class loader but not by control.
 */
final class DelegatingClassLoader extends ClassLoader
{
    /**
     * Construct a DelegatingClassLoader.
     *
     * @param parent The class loader that every request is delegated to.
     */
    DelegatingClassLoader(ClassLoader parent)
    {
        super(parent);
    }
}
