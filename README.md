 <div align="center">

# OfflineSkins Reloaded Plugin

**Offline skins & capes for Minecraft**

Spigot · 1.20.1 - newer

<br>

[Modrinth](https://modrinth.com/mod/offlineskins-reloaded) ·
[Discord](https://discord.gg/JesZkMUGen) ·
[GitHub](https://github.com/VoreZ78/OfflineSkins-Reloaded)

</div>

---

 <div align="center">

**OfflineSkins Reloaded Plugin is a tool to enable Share System for servers supporting bukkit/spigot**

</div>

---

## 1.0.0

> **A plugin focused on life-better Share System**

### What is in?

|     | Feature                          | Description                                                                              |
| --- |----------------------------------|------------------------------------------------------------------------------------------|
| 🌐 | **Share System** | Share cached skins and capes with other OfflineSkins Reloaded users on Dedicated servers |

---

# VOREZCORE FEATURES

### 🎨 Skins & Capes

* Share System

### ⚡ Performance

* Optimized networking
* Lightweight client-side and server-side operations
* Reduced unnecessary network requests

---

# CACHE SYSTEM

OfflineSkins Reloaded uses a local texture cache:

```text
cachedImages/
├── skins/
└── capes/
```

### Skins

Place skin textures inside:

```text
cachedImages/skins/
```

Example:

```text
cachedImages/skins/Steve.png
```

### Capes

Place cape textures inside:

```text
cachedImages/capes/
```

Example:

```text
cachedImages/capes/Steve.png
```

The filename must match the player's username.

---

# HD TEXTURES

OfflineSkins Reloaded supports high-resolution skins and capes.

HD textures can be enabled through the `allowHD` setting for supported servers.

The maximum allowed resolution can be configured through **Maximum HD Resolution**.

When HD textures are not allowed, oversized textures can be replaced with:

```text
SkinHDNotAllowed.png
CapeHDNotAllowed.png
```

This helps avoid unnecessary network traffic from high-resolution textures that cannot be used.

The local cache can contain textures using supported resolutions.

---

# SERVER SHARE SYSTEM

OfflineSkins Reloaded introduces a system for sharing cached player skins and capes between players.

The Share System allows compatible clients to synchronize their cached textures in LAN worlds and Dedicated servers without requiring external skin providers.

### Requirements

* All participating players must have OfflineSkins Reloaded installed.
* The host or a server must also have the mod/plugin installed.

### Share Cached

The **Share Cached** setting controls whether your cached skins and capes are shared with other players.

Only textures already available in the local cache are shared.

### Ping Share System

You can check is **Share System available on the server on in the LAN world**

### Lightweight Server Architecture

The server acts as a lightweight network relay between clients.

Texture data is transferred between players without maintaining a permanent server-side texture cache.

Players joining an existing session can also receive previously shared skins and capes.

---

# ORIGINAL PROJECT

OfflineSkins Reloaded is based on the original OfflineSkins project by **zlainsama**.

**Original repository**

https://github.com/zlainsama/OfflineSkins

---

# OFFLINESKINS RELOADED

**Author:** VoreZ

**Repository**

https://github.com/VoreZ78/OfflineSkins-Reloaded

---

# CONTENT WARNING

> ⚠️ OfflineSkins Reloaded may load skins and capes from third-party services.
>
> Third-party services may contain user-created content that can be provocative, offensive, disturbing or otherwise inappropriate.
>
> This content is **not controlled, moderated or endorsed** by the OfflineSkins Reloaded project.
>
> Use third-party skin and cape sources at your own discretion.

---

<div align="center">

### OfflineSkins Reloaded Plugin 1.0.0

**Offline textures. Better caching. Better networking. Better life**

Made by **VoreZ**

</div>