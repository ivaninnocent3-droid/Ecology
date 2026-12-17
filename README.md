# Ecology

A Fabric mod for Minecraft 26.3 that turns passive animals into a living simulation. Ecology is the animal half of a two-mod ecosystem; [Ecohaven](https://github.com/ivaninnocent3-droid/Ecohaven) builds the environment they live in.

**Requires:** Minecraft 26.3, Fabric Loader 0.20.1+, Fabric API and Java 25.

## Features

Supported animals: sheep, cows, pigs, chickens, wolves and horses.

- **Hunger and thirst.** Needs decay over time (more slowly in proper shelter). An animal at zero takes starvation damage.
- **Grazing.** Herbivores and omnivores eat grass and plants, leaving patched grass or dirt behind. They move on when an area can no longer feed the herd.
- **Water.** Thirsty animals find reachable water, share known sources with their herd, and explore when none is nearby.
- **Shelter.** At night, animals and herds look for roofed spots to rest.
- **Herds.** Animals form, join and leave herds of their own species, stay loosely together, and spread alarm when a player approaches.
- **Temperament and recognition.** Each species has its own fearfulness. Animals remember players who feed, heal or hit them, and herd members learn from each other.
- **Natural breeding.** Well-fed, well-watered adults occasionally breed on their own.
- **Predation.** Hungry wild wolves hunt prey. Prey killed this way drops no meat.
- **Ground recovery.** A custom patched-grass block lets grazed and shaded ground recover gradually.

## Debug commands

`/herd form|info|list|clear|debug`, `/need` and `/recognition` are development tools and require permission level 2.

## Building

```powershell
.\gradlew.bat build
```

Ecohaven compiles against `build/libs/ecology-1.0.0.jar`, so build Ecology before Ecohaven.

## License

CC0-1.0
