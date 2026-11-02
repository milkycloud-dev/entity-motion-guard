# Changelog

## 1.0.0 (2026-11-02)

First public release.

- Guard at the head of `Entity.move`: a non-finite movement, or one over 512 blocks per tick on any axis, becomes zero and the entity's velocity is reset.
- Rate-limited warning with entity type, UUID, dimension, position, vector, rider and vehicle.
- Limit adjustable with `-Dentitymotionguard.limit`.
- Mod icon.
