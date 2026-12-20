# Parallax Panorama

A client-side Fabric mod for Minecraft 26.2. The main menu panorama moves smoothly as you move the mouse.

Requires Java 25 and Fabric Loader 0.19.3 or later. The effect works without Fabric API or Mod Menu.

## Settings

With [Mod Menu](https://modrinth.com/mod/modmenu) installed, open **Mods → Parallax Panorama → Configure** from the main menu. Move the mouse to preview changes on the background. When configuring in a world, return to the main menu to see the effect.

* **Mouse parallax** turns the effect off without losing your settings.
* **Strength** controls how far the panorama moves. Try 50% for subtle movement, 100% for the default or 200% for the maximum. At 0% the mouse has no effect.
* **Horizontal movement** and **Vertical movement** can be reversed independently.
* **Reset to defaults** restores the original movement and enables the effect.

Changes apply immediately. **Done** and **Esc** both save changes and return to the previous screen.

Without Mod Menu, close the game and edit `config/parallaxpanorama.properties`. The defaults are `enabled=true`, `strength=1.0` (range 0–2), `x_direction=-1` and `y_direction=1`. Switch either direction between -1 and 1 to reverse it.
