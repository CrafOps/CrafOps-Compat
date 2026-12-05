# Figura ping resync

ผู้เล่นที่เข้ามาทีหลังไม่ได้ ping ที่ส่งไปก่อนหน้า โมดูลนี้จำ arguments ล่าสุดของ ping `sync_*`
ของ avatar ตัวเอง แล้วส่งซ้ำเมื่อมีผู้เล่นใหม่ ติดตั้งเฉพาะเครื่องเจ้าของ avatar
อ้างอิงซอร์ส Figura แท็ก `0.1.6` (Minecraft 1.20.1)

## จุดที่ inject

| คลาส / เมธอด | วิธี | เหตุผล |
|---|---|---|
| `lua.api.ping.PingFunction#invoke(Varargs)` ตรงการเรียก `NetworkStuff.sendPing(IZ[B)V` | `@ModifyArg` index 2 (อ่านอย่างเดียว) | จุดเดียวที่ script เรียก ping: ผ่านเช็ก `isHost` แล้ว, มี `id` กับ `owner`, args เป็น `byte[]` แล้ว |
| `avatar.Avatar#clean()` | `@Inject` HEAD | `UserData.clear()` เรียกทุกครั้งที่ reload, เปลี่ยน หรือล้าง avatar |

การส่งซ้ำเรียก `NetworkStuff.sendPing(id, false, data)` ตรง ๆ ไม่ผ่าน `PingFunction` จึงไม่ถูกจำซ้ำ
และ `sync = false` ทำให้ backend ไม่สะท้อนกลับมารันที่เครื่องเรา

## ไฟล์

- `common/.../client/figura/` : `FiguraSyncModule` (tick), `ReplayScheduler`, `JoinDetector`, `PingMemory`, `FiguraSyncSettings` (ค่าดีเลย์)
- `common/.../client/mixin/compat/figura/` : mixin สองตัว
- `common/src/main/resources/crafops-compat.client.mixins.json` และ `client/CraftOpsMixinPlugin` : เปิด mixin เฉพาะเมื่อมีมอดเป้าหมาย
- `fabric/.../CrafopsCompatFabricClient`, `forge/.../CrafopsCompatForgeClient` : ผูก client tick
- `common/build.gradle`, `gradle.properties` : `modCompileOnly` Figura
- `fabric.mod.json`, `mods.toml` : Figura และ Emotecraft เป็นตัวเลือก

## Config (`config/crafops_compat.json`)

```json
"figura": { "resyncPings": true },
"debug":  { "figuraSync": false }
```

## ทดสอบด้วยผู้เล่น 2 คน

A = เจ้าของ avatar (Figura + CrafOps-Compat), B = คนดู (Figura อย่างเดียว)

1. A ตั้ง `debug.figuraSync = true` แล้วเปิดเกม
2. A ใส่ avatar ที่มี `examples/figura_sync_example.lua` และ **อัปโหลดขึ้น Figura backend** (avatar ที่ยังไม่อัปโหลดจะไม่ส่ง ping)
3. A เข้าเซิร์ฟ รอเกิน 5 วินาที แล้วกด toggle ซ่อน armor; log ต้องขึ้น `remembered sync_armor`
4. B เข้าเซิร์ฟและยืนให้เห็น A
5. log ของ A: `new player, replay scheduled` แล้วประมาณ 5 วินาทีต่อมา `replayed ping id=...` ห่างกัน 1 วินาที
6. B ต้องเห็น armor ของ A ถูกซ่อน
7. ให้ B ออกแล้วเข้าใหม่ ต้องเห็นรอบส่งซ้ำอีก 1 รอบ
8. A reload avatar: log ต้องขึ้น `avatar removed, memory cleared`
9. เทียบ: ตั้ง `figura.resyncPings = false` แล้วทำข้อ 3-4 ใหม่ B จะเห็นค่าเริ่มต้น

## ข้อจำกัด

- B ต้องโหลด avatar ของ A เสร็จก่อน ping มาถึง ไม่อย่างนั้น Figura ทิ้ง ping (เช่น B อยู่ไกลจนยังไม่โหลด หรือเน็ตช้า) เพิ่ม `QUIET_TICKS` ได้
- ผู้เล่นที่เข้ามาภายใน 5 วินาทีแรกหลังเราเข้าเซิร์ฟถูกนับเป็นรายชื่อตั้งต้น
- ใช้ player list ของเซิร์ฟ: คนที่เดินเข้ามาในระยะแต่อยู่ในเซิร์ฟอยู่แล้วไม่ทำให้ส่งซ้ำ
- rate limit จริงอยู่ที่ backend ซึ่งซอร์ส client ไม่บอกตัวเลข จึงส่งห่าง 1 วินาที และหยุดรอเมื่อมี ping ล่าสุดตั้งแต่ 4 ตัว
- Figura เวอร์ชันอื่นอาจเปลี่ยนเมธอดเหล่านี้ mixin ตั้ง `require = 0` จึงไม่ crash แต่จะไม่ทำงาน
