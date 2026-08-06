# Stylish Effects JEI Fix

A one-fix compatibility mod for Minecraft 1.20.1 (Forge). It stops JEI's item list from being
pushed aside while status effects are active, and does nothing else.

- **Minecraft**: 1.20.1 / **Loader**: Forge 47+ / **Side**: client only
- **Requires**: JEI `[15.3.0,)` — optional: Stylish Effects `[8.0,)`
- **License**: MIT
- **Remove this mod once Stylish Effects starts using JEI's official API.**

## The problem

JEI registers an exclusion zone for the place where **vanilla** draws status effect icons, so its
item list does not overlap them. Stylish Effects replaces that vanilla display with its own and
registers its own exclusion zone — so JEI's vanilla zone has to be removed, or the item list gets
pushed aside for a place where nothing is drawn.

Stylish Effects does that removal with a mixin:

```text
stylisheffects.common.mixins.json : integration.jei.InventoryEffectRendererGuiHandlerMixin
  → mezz.jei.library.plugins.vanilla.InventoryEffectRendererGuiHandler
```

**That target no longer exists.** JEI moved the class into `...vanilla.gui.` on 2024-08-08
("Move JEI out of the way of Toasts"). Every launch logs:

```text
@Mixin target mezz.jei.library.plugins.vanilla.InventoryEffectRendererGuiHandler was not found
    stylisheffects.common.mixins.json:integration.jei.InventoryEffectRendererGuiHandlerMixin
```

and the item list is displaced whenever the player has an effect. Upstream report with
screenshots: <https://github.com/Fuzss/stylisheffects/issues/17>

## Why a mixin is the wrong tool here

**This is the second time the mixin has broken.** Fuzs hit it in 2023 and asked JEI for a proper
API: <https://github.com/mezz/JustEnoughItems/issues/3168>

> So far I've used a mixin to disable JEI zones from registering, but since that recently broke,
> I guess it's a good time to ask for a proper way in the api.

JEI implemented it (2024-01-28, "Close #3168 Implement IJeiFeatures to let mods disable the
InventoryEffectRendererGuiHandler"). As of Stylish Effects v8.0.3 the API is still unused —
the jar references neither `IJeiFeatures` nor the registration entry point.

## What this mod does

```java
@Override
public void registerAdvanced(IAdvancedRegistration registration) {
    if (!ModList.get().isLoaded("stylisheffects")) return;   // nothing to compensate for
    registration.getJeiFeatures().disableInventoryEffectRendererGuiHandler();
}
```

That is the whole mod. No mixin, so JEI moving its internals again will not break it.

⚠ **The entry point differs by JEI version.** On JEI 15.21.0.140 (what we ship) `IJeiFeatures`
is reached through `IAdvancedRegistration#getJeiFeatures()`. Newer JEI adds
`IModPlugin#configureJei(IJeiFeatures)` — that method does **not** exist in 15.21.0.140, so do not
"modernise" this to `configureJei` without checking the jar we actually ship.

⚠ The guard on `stylisheffects` matters: with Stylish Effects removed, disabling JEI's handler
would make JEI overlap the **vanilla** effect icons.

## How it was verified

`getGuiExtraAreas` in JEI's handler checks the flag **on every call** (first instruction: if the
feature is disabled, return an empty list) — the same result the broken mixin was forcing.
Read from the shipped jar with `javap -c`, not from documentation.

Club notes: `worlds/world-3/mod-notes/stylisheffects.md`
