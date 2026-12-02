# Interface design

The current direction is a quiet, minimal dashboard. Count, trend, and goal information get the strongest hierarchy. Everyday cards use borderless surfaces with restrained corners, and the background uses a soft blue or charcoal gradient. Platform rows use the installed app's launcher icon where available, with bundled brand icons as fallbacks.

The earlier liquid-glass exploration was based on [rdev/liquid-glass-react](https://github.com/rdev/liquid-glass-react). Native Android cannot use that React component directly. The shader implementation remains in `LiquidGlass.kt` for small optional accents, but large tinted panels were removed after visual review on an Android emulator.

## Emulator previews

![Dark dashboard](previews/dashboard-clean-dark.png)

![Light dashboard](previews/dashboard-clean-light.png)

![Dark analytics](previews/analytics-clean-dark.png)

![Light settings](previews/settings-clean-light.png)

![Dark goals](previews/goals-clean-dark.png)

![Dark history](previews/history-clean-dark.png)
