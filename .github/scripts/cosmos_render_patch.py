"""Apply COSMOS Android rendering changes to the pinned GPL Celestia source."""
from pathlib import Path
import re
import sys

root = Path(sys.argv[1])

def replace_once(text, old, new):
    if text.count(old) != 1:
        raise RuntimeError(f"Expected exactly one upstream match: {old[:80]}")
    return text.replace(old, new, 1)

core_path = root / "src/celestia/celestiacore.cpp"
core = core_path.read_text()
core = replace_once(core, """        auto focusRay = focusZoomingEnabled ? std::make_optional(getPickRay(focusX, focusY, view)) : std::nullopt;
        sim->scaleOrbitDistance(scale, focusRay);""", """        // COSMOS: a unit-scale event marks the start of a touch pinch.
        // Choose a reference once; changing it every frame produces jumps.
        if (scale == 1.0f)
        {
            auto ray = getPickRay(focusX, focusY, view);
            float tolerance = sim->getActiveObserver()->getFOV() /
                static_cast<float>(metrics.height) * this->pickTolerance;
            Selection target = sim->pickObject(ray, renderer->getRenderFlags(), tolerance);
            if (target.getType() != SelectionType::Body && target.getType() != SelectionType::Star)
                target = sim->getSelection();

            if (!target.empty())
            {
                sim->setSelection(target);
                if (sim->getFrame()->getRefObject() != target)
                    sim->setFrame(ObserverFrame::CoordinateSystem::Ecliptical, target);
            }
            return;
        }
        // Preserve the reference direction instead of chasing a moving finger midpoint.
        sim->scaleOrbitDistance(scale, std::nullopt);""")
core_path.write_text(core)

colors_path = root / "src/celengine/rendercolors.cpp"
colors = colors_path.read_text()
palette = {
    "StarOrbit": "0.54f, 0.63f, 0.74f, 0.24f",
    "PlanetOrbit": "0.62f, 0.73f, 0.86f, 0.43f",
    "DwarfPlanetOrbit": "0.59f, 0.65f, 0.76f, 0.31f",
    "MoonOrbit": "0.50f, 0.64f, 0.75f, 0.23f",
    "MinorMoonOrbit": "0.50f, 0.64f, 0.75f, 0.15f",
    "AsteroidOrbit": "0.63f, 0.63f, 0.66f, 0.18f",
    "CometOrbit": "0.67f, 0.73f, 0.80f, 0.24f",
    "SpacecraftOrbit": "0.62f, 0.72f, 0.76f, 0.28f",
    "SelectionOrbit": "0.49f, 0.81f, 0.98f, 0.82f",
    "PlanetLabel": "0.78f, 0.85f, 0.94f",
    "SelectionCursor": "0.49f, 0.81f, 0.98f",
}
for key, value in palette.items():
    pattern = r"(/\*\s*" + re.escape(key) + r"\s*\*/\s*)Color\([^\n]*\)"
    colors, count = re.subn(pattern, lambda m: m.group(1) + "Color(" + value + ")", colors)
    if count != 1:
        raise RuntimeError(f"Unexpected color matches for {key}: {count}")
colors_path.write_text(colors)

render_path = root / "src/celengine/render.cpp"
render = render_path.read_text()
render = replace_once(render, "double subdivisionThreshold = pixelSize * 40.0;", "double subdivisionThreshold = pixelSize * 18.0;")
render_path.write_text(render)
print("COSMOS: stable pinch anchor, soft orbit colors and finer curves applied.")
