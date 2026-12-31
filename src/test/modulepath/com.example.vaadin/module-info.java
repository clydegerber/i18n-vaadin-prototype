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
