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
`AssociativeI18NProvider` reads the same base name with i18n-core and otherwise
behaves the same way:

- a locale without a bundle gets the base bundle, not the JVM's default locale
- a missing key comes back as `!fr: key`, and a missing bundle as the key
- arguments are formatted with `MessageFormat`

`getResourceBundle(locale)` returns the bundle itself, for typed entries such as
arrays, which `getTranslation` can't return. Register a subclass that names the
application's locales:

```java
public class AppI18NProvider extends AssociativeI18NProvider
{
    public AppI18NProvider()
    {
        super(List.of(Locale.ENGLISH, Locale.FRENCH));
    }
}
```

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
```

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

Checked in headless Chrome:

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

## Not tested yet

- registering the provider with the `i18n.provider` property instead of as a
  Spring bean
- the module path
- session replication in a running cluster; the tests serialize UIs directly

## Requirements

- Java 21 or later, which Vaadin 25 requires
- an i18n-core version with `LocalizationSettings` and a serializable
  `LocalizationDelegate`. At the time of writing, that's only the unreleased
  snapshot.
