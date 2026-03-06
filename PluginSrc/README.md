# EndlessEmber_MetallurgyBridge (PluginSrc)

Ziel: Optionaler Bridge-Mod zwischen **Endless Ember** und **Metallurgy 2**.

## Prinzip
- Ohne Metallurgy: Bridge macht nichts, kein Crash, kein Einfluss auf Endless Ember.
- Mit Metallurgy: Bridge darf additive Rezepte/Features registrieren.
- Keine Überschreibung des Core-Flows von Endless Ember.

## Aktueller Stand
- `EndlessEmberMetallurgyBridgePlugin` angelegt.
- Runtime-Guard auf Mod-Präsenz (reflection-basiert, fail-safe).
- Placeholder für Rezept-/Asset-Registrierung vorhanden.

## Nächste Schritte
1. Konkrete Metallurgy-Item-IDs sammeln.
2. Additive Bridge-Rezepte definieren (eigener Namespace, z. B. `DXBridge_*`).
3. Registrierungslogik im Plugin ergänzen.
4. Matrix testen:
   - Endless Ember only
   - Endless Ember + Metallurgy (ohne Bridge)
   - Endless Ember + Metallurgy + Bridge
