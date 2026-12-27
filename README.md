<div align="center">
<img src="docs/aichat/icon.svg" width="112" alt="AiChat">

# AiChat

**พื้นที่เขียนโค้ดกับ AI บนมือถือ Android**

[ดาวน์โหลด APK](https://github.com/HaruZaki-Natari/AiChat/releases/latest)
</div>

## มีอะไรบ้าง
- Agent: Antigravity, Claude Code, **OpenCode**, **Codex**, DeepSeek Harness
- ใส่คีย์ AI ของตัวเองได้หลายรูปแบบ (OpenAI / Anthropic / Gemini compatible, OpenRouter, โมเดลในเครื่อง ฯลฯ)
- Terminal Linux, ตัวแก้โค้ด + Git, เบราว์เซอร์, MCP, Plugins, Skills, ธีม

## เริ่มใช้งาน
1. ติดตั้ง APK แล้วเปิดแอพ รอให้ตั้งค่าสภาพแวดล้อม Linux (ต้องต่ออินเทอร์เน็ต)
2. ไปที่ **Settings → Agents** แล้วเปิด OpenCode หรือ Codex (แอพจะดาวน์โหลดจากผู้พัฒนาตัวนั้น)
3. ล็อกอินหรือใส่ API key ของคุณในหน้าของ Agent

## ข้อจำกัดที่ควรรู้
- แอพเสริม **Termux:X11** (เดสก์ท็อป Linux) และ **Termux:API** ของ AntiGem ใช้กับ AiChat ไม่ได้ เพราะผูกกับชื่อแพ็กเกจและกุญแจของ AntiGem
- ภาษาที่ดาวน์โหลดเพิ่มและคู่มือบางส่วนยังใช้ชื่อ AntiGem
- ปลั๊กอิน, Pet, Mini apps และไฟล์ดาวน์โหลดเสริมบางอย่างยังมาจาก repo ของ AntiGem

## กุญแจเซ็น APK (ตั้งครั้งเดียว)
ไปที่ **Settings → Secrets and variables → Actions** สร้าง secret ชื่อ `RELEASE_KEYSTORE_BASE64`
(keystore alias `antigem`, รหัส `123456`) จากนั้นรัน **Actions → Build & Release APK → Run workflow**
ห้าม commit ไฟล์ keystore ลง repo

## ออกเวอร์ชันใหม่
แก้ `version_code` (เพิ่มขึ้น) และ `version_name` ใน `version.json` แล้ว push ขึ้น `main`

## ที่มาและสัญญาอนุญาต
ต่อยอดจาก [AntiGem](https://github.com/antigem/antigem) โดย Santosh Kurmi ภายใต้ [GPLv3](LICENSE) ดู [NOTICE.md](NOTICE.md)
