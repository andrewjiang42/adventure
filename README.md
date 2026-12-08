# Slay the Dragon

Text adventure game written in Clojure. Player enters a dragon's cave and must slay the dragon in its den to win.

## Running it

```
clojure -M:run
```

This calls `-main` in `adventure.core`.

## Rooms

There are over 8 rooms in this game. Play the game to explore the cave and discover the many rooms.

## Items

There are many items in this game. All items have a description and a name. There are three unlockable items in this game.

## Adventurer/Gameplay

The adventurer starts at the gate entrance of the dragon's cave. They start with a torch, a sword, and a shield. The torch is used to see the items around them, the sword is used to attack enemies, and the shield is used to defend against enemies. The adventurer also starts off with a health of 100. The health, sword, and shield can be upgraded by defeating enemies and/or unlocking chests.

The player enters commands to move around the many rooms. A room can have items and/or enemies. The player slowly upgrades their health, attack, and defense as they progress through the map by fighting enemies and obtaining keys to unlock the different types of chests in the den. Once the player is ready, they can battle the dragon inside its den. If the player defeats the dragon, they win and escape the cave.

## Commands

Cardinal directions: Either explicitly type the direction (go is optional) or use WASD to move between rooms.

- North: ```w, north, go north```

- South: ```s, south, go south```

- East: ```d, east, go east```

- West: ```a, west, go west```


Item commands:

- Look for items in a room: ```l, look, look around```
- Examine an item: ```e [item], examine [item]``` (e.g. examine torch)
- List player's current inventory: ```i, inventory```
- Grab an item to inventory: ```g [item], grab [item]```
- Remove an item from inventory: ```u [item], unload [item]```
- Unlock an unlockable item such as a chest: ```unlock [item]```


Other commands:

- Fight an enemy: ```fight object``` (may need to fight multiple times to defeat an enemy)
- Get player's health, attack, and defense values: ```info```
- Quit game: ```quit```
