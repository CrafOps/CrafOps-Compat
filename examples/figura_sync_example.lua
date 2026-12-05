-- ตัวอย่าง: ปุ่ม toggle บน action wheel ที่ผู้เล่นที่เข้ามาทีหลังก็เห็นค่าเดียวกัน
-- ใช้คู่กับ CrafOps-Compat ฝั่งเจ้าของ avatar เท่านั้น คนดูใช้ Figura ปกติ

-- ค่าเริ่มต้น (สิ่งที่คนดูเห็นถ้ายังไม่เคยได้ ping)
local armorVisible = true
local hatVisible = true

local function applyArmor() vanilla_model.ARMOR:setVisible(armorVisible) end
local function applyHat() vanilla_model.HAT:setVisible(hatVisible) end

-- ชื่อต้องขึ้นต้นด้วย sync_ ถึงจะถูกจำและส่งซ้ำ
-- ส่ง "ค่าที่ต้องการ" เสมอ ห้ามเขียนแบบสลับค่า เพราะคนเก่าจะได้ ping ซ้ำด้วย
function pings.sync_armor(visible)
    armorVisible = visible
    applyArmor()
end

function pings.sync_hat(visible)
    hatVisible = visible
    applyHat()
end

applyArmor()
applyHat()

if host:isHost() then
    local page = action_wheel:newPage()
    action_wheel:setPage(page)

    page:newAction()
        :title("Armor: hidden")
        :toggleTitle("Armor: shown")
        :item("minecraft:iron_chestplate")
        :toggled(armorVisible)
        :onToggle(function(state) pings.sync_armor(state) end)

    page:newAction()
        :title("Hat layer: hidden")
        :toggleTitle("Hat layer: shown")
        :item("minecraft:leather_helmet")
        :toggled(hatVisible)
        :onToggle(function(state) pings.sync_hat(state) end)
end
