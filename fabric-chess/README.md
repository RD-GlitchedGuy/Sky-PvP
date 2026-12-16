# BlockChess Fabric client mod (Minecraft 26.3)

A client-side multiplayer chess lounge with a custom GUI, legal move highlights, chat-synced invitations and moves, and Minecraft's 3D item models used as voxel chess pieces. Both players install this mod; the server does not.

## Install

Use Minecraft Java 26.3 with Fabric Loader, Fabric API, and Java 25. Put the built `blockchess-client-1.0.0.jar` in the `.minecraft/mods` folder for both players.

## Play

Press **O** to open the lounge. One player creates a table; the other accepts the invite in the lounge. Both players must be connected to the same server and able to send chat. Click a piece, then a highlighted square. Chat transport messages are hidden by the mod for clients that have it installed.

This client-only version uses the server's normal player chat as its relay because a pure client mod cannot open a direct connection to another player. Chess rules currently cover ordinary movement, captures, and promotion to a queen. Castling, en passant, and check/checkmate validation are not implemented yet.

