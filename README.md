# i18n-vaadin prototype

Connects i18n-core to Vaadin Flow, in three pieces:

| Class | Purpose |
|---|---|
| `AssociativeI18NProvider` | A Vaadin `I18NProvider` that reads translations with i18n-core, so they can be JSON, XML, properties or Java class bundles |
| `VaadinLocalizationSettings` | Starts each new `Localizable` in the current UI's locale, and makes its bundles fall back to the base bundle as Vaadin's translations do |
| `LocalizableComposite` | A `Composite` that is also a `Localizable`, with its own bundle, and follows its UI's locale changes |

The prototype depends on the i18n-core version named in `pom.xml`. That is
currently an unreleased snapshot, which you have to build and install locally
first.

## Why Vaadin fits i18n-core

Vaadin keeps a locale for each UI, and when `UI.setLocale` (or
`VaadinSession.setLocale`) changes it, it notifies every attached component
that implements `LocaleChangeObserver`. That is the model i18n-core is built
around: objects that own a locale and react to locale-change events, as Swing
components do in i18n-swing. `LocalizableComposite` connects the two, so a
component gets i18n-core's bundle per class, bundle inheritance and typed
entries, and updates itself when the UI's language changes.

## The translation provider

Vaadin's own `DefaultI18NProvider` reads `vaadin-i18n/translations*.properties`
with a control of its own, so it never sees JSON or XML.
`AssociativeI18NProvider` reads the same base name with i18n-core's
`NamespaceBundleLoader`, which works in any class loader and on the module
path, and otherwise behaves the same way:

- a locale without a bundle gets the base bundle, not the JVM's default locale
- a missing key comes back as `!fr: key`, and a missing bundle as the key
- arguments are formatted with `MessageFormat`

`getResourceBundle(locale)` returns the bundle itself, for typed entries such as
arrays, which `getTranslation` can't return. Register a subclass that names the
application's locales, as a Spring bean in a Spring application, or with the
`i18n.provider` property otherwise:

```java
public class AppI18NProvider extends AssociativeI18NProvider
{
    public AppI18NProvider()
    {
        super(List.of(Locale.ENGLISH, Locale.FRENCH));
    }
}
```

In a Spring Boot application, the property alone doesn't work while
`vaadin-i18n/*.properties` files exist: Vaadin's auto-configuration then
registers its own `DefaultI18NProvider` bean, and a bean takes precedence over
the property. Register the provider as a bean instead.

## Localizable components

`VaadinLocalizationSettings` is registered in
`META-INF/services/com.vaadin.flow.server.VaadinServiceInitListener`, so Vaadin
installs it when its service starts. A component created in a UI's thread then
starts in that UI's locale. In a background task, read the locale with
`ui.getLocale()` first and pass it to the object's constructor.

A component extends `LocalizableComposite` and updates its content from its
bundle when the locale changes:

```java
public class Greeting extends LocalizableComposite<Span>
{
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
```

Its bundle is `GreetingBundle` in any of the four formats, next to the class.

## The module path

On the module path, the application module provides its translations and each
component's bundles through i18n-core's `AssociativeResourceBundleProvider`, as
for any `Localizable` class. i18n-core loads them on that module's behalf,
through the provider interface the JDK derives from each name: for the
translations `com.example.translations`, the interface
`com.example.spi.translationsProvider`, and for a component
`com.example.Greeting`, `com.example.spi.GreetingProvider`. The translations'
base name therefore needs a package; pass it to the provider's constructor.

For each interface, the module declares `uses` and `provides`. It exports the
interfaces' package to `dev.javai18n.core` and opens the package that contains
the bundle files:

```java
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
```

i18n-core logs a warning when a module lacks the `uses` or the export. A
translation missing for a locale falls back to the base translation, as on the
class path, not to the JVM's default locale. See
`src/test/modulepath/com.example.vaadin`. Vaadin's jars, and the prototype's,
are automatic modules.

## Serialization

A `LocalizableComposite` can be serialized with its UI and session, as for
session replication. This needs an i18n-core version with a serializable
`LocalizationDelegate`. The delegate writes the component's locale and its
listeners, and loads the bundle again when it's first needed after
deserialization.

Each listener must be serializable. `LocalizableComposite` has an
`addLocaleEventListener` overload that takes a
`SerializableLocaleEventListener`, and Java chooses it for a lambda, so
`addLocaleEventListener(event -> refresh())` is serializable without a cast. This
follows Vaadin's own listener interfaces, which extend `Serializable`.
i18n-core's `LocaleEventListener` doesn't, because i18n-fx's controls implement
it, and they can't be serialized.

## Tests

```bash
mvn test
./run-modulepath-test.sh
```

The module-path script packages the prototype as an automatic module, compiles
the application module, and runs its checks on a JVM whose default locale is
German. `I18N_CORE` overrides the i18n-core version in `pom.xml`.

The tests use UIs without a session, which is enough for Vaadin to deliver
locale changes. They cover the three formats, the fallback, Vaadin's results for
missing keys and bundles, typed entries, and components that start in their
UI's locale, follow its changes, take the locale of the UI they're attached to,
and stop following a UI they're removed from. One test shows Vaadin's own
provider finding only the properties translation. `TestSerialization`
round-trips a component and a UI containing one, and checks that the copy
still follows locale changes.

## The demo application

`demo/` is a Spring Boot and Vaadin application that registers
`AppI18NProvider` as a Spring bean and shows a translation, a `Greeting`
component, and the locale the component was created in. Install the prototype
first, then run it:

```bash
mvn install
cd demo
mvn spring-boot:run
```

The first start runs Vaadin's frontend build, which takes a few minutes. Then
open http://localhost:8097/. A `lang` query parameter, such as `?lang=fr`,
changes the UI's locale.

The page also shows which provider Vaadin uses. Checked in headless Chrome:

| Request | Translation | Greeting | Created in |
|---|---|---|---|
| browser language English | Hello, Ada! | Welcome | en |
| browser language French | Bonjour, Ada ! | Bienvenue | fr |
| browser language German | Hallo, Ada! | Willkommen | de |
| `?lang=fr` | Bonjour, Ada ! | Bienvenue | en |
| `?lang=ja` | Hello, Ada! | Welcome | en |

The browser-language rows show Vaadin choosing the session locale from the
provider's locales, and the component starting in it, which means Vaadin
installed `VaadinLocalizationSettings` from its service registration. The
`lang` rows show components following a locale change after they were created,
and Japanese falling back to the base bundle. The French translation and
greeting come from XML and JSON bundles, which Vaadin's own provider can't
read.

### The `i18n.provider` property

With the `no-bean` profile, `AppI18NProvider` isn't a bean:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=no-bean \
    "-Dspring-boot.run.arguments=--vaadin.i18n.provider=dev.javai18n.vaadin.demo.AppI18NProvider --vaadin.i18n.location-pattern=classpath*:/no-such-folder/*.properties"
```

The location pattern turns off Vaadin's own provider bean, so that Vaadin reads
the property, as it does outside Spring. It then creates `AppI18NProvider`, and
a French browser gets "Bonjour, Ada !" and "Bienvenue". Without the property,
Vaadin's `DefaultI18NProvider` finds only the German properties file, offers
only German, and a French browser gets German.

### Session persistence

The `persistence` profile makes Tomcat write sessions to `target/sessions` when
it stops and read them back when it starts, and turns on
`vaadin.devmode.sessionSerialization.enabled`, without which Vaadin leaves the
UIs out of a serialized session in development mode. The `/preserved` view
keeps its components when the page is reloaded in the same browser tab, and
shows an id chosen when it was created.

In one headless Chrome tab, driven through the DevTools protocol:

| Step | Instance id | Greeting |
|---|---|---|
| load `/preserved` | 5a82db7f-… | Welcome |
| reload with `?lang=de` | 5a82db7f-… | Willkommen |
| stop and restart the server, load with `?lang=fr` | 5a82db7f-… | Bienvenue |

The same id after the restart shows that the view and its `Greeting` were
deserialized from disk, and the French greeting that the component's delegate
and lambda listener still work. With a `LocalizableComposite` whose delegate
was `transient`, the same step failed with a `NullPointerException`.

## Not tested yet

- replication between the servers of a cluster; the test restores a session on
  one server

## Requirements

- Java 21 or later, which Vaadin 25 requires
- an i18n-core version with `LocalizationSettings`, `NamespaceBundleLoader` and
  a serializable `LocalizationDelegate`. At the time of writing, that's only the
  unreleased snapshot.
