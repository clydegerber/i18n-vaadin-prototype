/**
 * An application module that keeps its translations and a component's bundles in i18n-core bundles, for testing
 * the prototype on the module path. It provides i18n-core's provider for both, exports the provider interfaces, and
 * opens the package that contains the bundles. The component's bundles are looked up from this module, by the
 * callback it registers, so it uses that provider interface; the translations are looked up by i18n-core's
 * NamespaceBundleLoader, which needs no uses declaration.
 */
module com.example.vaadin {
    requires dev.javai18n.core;
    requires dev.javai18n.vaadin;
    requires com.vaadin.flow.server;
    exports com.example.spi;
    opens com.example;
    uses com.example.spi.GreetingProvider;
    provides com.example.spi.translationsProvider with com.example.spi.ModuleProviderImpl;
    provides com.example.spi.GreetingProvider with com.example.spi.ModuleProviderImpl;
}
