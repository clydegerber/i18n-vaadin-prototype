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
/**
 * An application module that keeps its translations and a component's bundles in i18n-core bundles, for testing
 * the prototype on the module path. i18n-core loads both on this module's behalf, through the provider interfaces
 * the JDK derives from their names, so the module provides i18n-core's provider for each interface, declares uses
 * for it, exports the interfaces to i18n-core, and opens the package that contains the bundles.
 */
module com.example.vaadin {
    requires dev.javai18n.core;
    requires dev.javai18n.vaadin;
    requires com.vaadin.flow.server;
    exports com.example.spi to dev.javai18n.core;
    opens com.example;
    uses com.example.spi.translationsProvider;
    uses com.example.spi.GreetingProvider;
    provides com.example.spi.translationsProvider with com.example.spi.ModuleProviderImpl;
    provides com.example.spi.GreetingProvider with com.example.spi.ModuleProviderImpl;
}
