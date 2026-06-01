# Save files (development)

Bundled example: `example-game-v1.json` (schema v1, cube coordinates `q,r`).

At runtime the game writes saves to:

`$HOME/.bananarepublic/saves/slot_0.json` ... `slot_4.json`

Override directory for tests:

`-Dbananarepublic.saves.dir=/path/to/dir`
