# tiAuth [![CodeFactor](https://www.codefactor.io/repository/github/1050tit0p/tiauth/badge)](https://www.codefactor.io/repository/github/1050tit0p/tiauth)
Authorization plugin for BungeeCord and Velocity

---

### Features:
- Dialog window support `(1.21.6+)`
  - Interactive window with a password input field
- Premium mode
  - Allows licensed players to skip password entry by activating local `online-mode true`
- Session support
  - Allows players to skip password entry for a certain period after successful authentication
- Two-factor authentication
  - Supports account linking with Google Authenticator, Discord, and Telegram via [tiAuth-SocialAddon](https://github.com/1050TIt0p/tiAuth-SocialAddon)
- Multiple database types support
  - Supports `SQLite`, `H2`, `MySQL`, `PostgreSQL`
- Virtual server
  - Virtual server for auth server powered by [PicoLimbo](https://github.com/Quozul/PicoLimbo/)

---

### Commands:
#### For players:
- `/register <password> <password>` - Register an account
- `/login <password>` - Log in
- `/logout` - Destroy session
- `/changepassword <old password> <new password>` - Change password
- `/premium` - Enable premium mode
- `/unregister` <password> - Delete account

#### For administrators:
- `/tiauth reload` - Reload config
  - Permission: `tiauth.admin.commands.reload`
- `/tiauth info <player>` - Show account info
  - Permission: `tiauth.admin.commands.info`
- `/tiauth stats` - Show account statistics, active sessions, and temporary IP bans
  - Permission: `tiauth.admin.commands.stats`
- `/tiauth accounts <player/IP>` - Find accounts that share a registration or last login IP address
  - Permission: `tiauth.admin.commands.accounts`
- `/tiauth unregister <player>` - Delete player account
  - Permission: `tiauth.admin.commands.unregister`
- `/tiauth changepassword <player> <password>` - Change player password
  - Permission: `tiauth.admin.commands.changepassword`
- `/tiauth forcelogin <player>` - Force login player
  - Permission: `tiauth.admin.commands.forcelogin`
- `/tiauth logout <player>` - Clear the saved session and disconnect the player if logged in. Premium auto-login stays enabled.
  - Permission: `tiauth.admin.commands.logout`
- `/tiauth migrate <sourceplugin> <sourcedatabase> [file] [user] [password] [host] [port] [name]` - Migrate database from other plugins/database type
  - Permission: `tiauth.admin.commands.migrate`
  - Source plugins: `tiauth`, `mcauth`, `limboauth`, `authme`, `nlogin`, `baronessauth`
  - BaronessAuth (H2): copy `plugins/BaronessAuth/internal/H2/BaronessAuth.mv.db` into the tiAuth folder and run `/tiauth migrate baronessauth h2 BaronessAuth SA empty`
  - BaronessAuth premium players keep their Mojang UUIDs by default, tiAuth gives premium players offline-mode UUIDs, so data bound to UUIDs on backend servers may need to be converted
