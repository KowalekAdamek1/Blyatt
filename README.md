# AutoFurtka + AutoPlant (Fabric 1.21.11)

Java 21. Open the menu with Right Shift.

## Build
Push this project to GitHub. The workflow in `.github/workflows/build.yml` builds the mod and uploads the JAR as an Actions artifact.

## AutoPlant
Enable AutoPlant, choose the seed type, then hold/use a hoe while targeting farmland. The helper selects the matching seed from the hotbar and sends a look packet toward the farmland before interacting, then restores the local view.

**Limitations:** this is a client-side helper; server anticheat/server rules may reject or flag automated interactions/rotation packets. Test in a private world first. `AntiBreak` is currently a UI placeholder and does not cancel mining packets. AutoPlant targets only the farmland currently under the crosshair; it does not scan or plant an entire farm.
