# Chevron example addon

This addon uses only the public package `com.chevron.mod.api`. It registers one world,
one gate address, one traveler trade and one galaxy record line, and it listens to
the `GATE_TRAVEL` event.

The root `./gradlew build` builds the main mod and then the example. To build only the
example after the main jar exists:

```
./gradlew build
./gradlew -p examples/example-addon build
```

The jar is written to `examples/example-addon/build/libs/chevron-example-addon-1.0.0.jar`.
The service file `META-INF/services/com.chevron.mod.api.ChevronAddon` lets Chevron load
the addon through `ServiceLoader` during startup.
