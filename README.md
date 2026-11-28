# NinthAnnouncements

Timed server announcements for Paper 1.21.11 with MiniMessage formatting.

## Commands
- `/announcements reload` reloads the config
- `/announcements broadcast <message>` sends a message to everyone

Permission: `announcements.admin`

## Build
Requires JDK 21 and Maven.

    mvn clean package

The jar is created in `target/`. Drop it in your server's `plugins/` folder.
