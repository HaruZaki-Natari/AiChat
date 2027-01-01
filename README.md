<div align="center">
<img src="docs/aichat/crimson.png" width="112" alt="Crimson">

# Crimson

**พื้นที่เขียนโค้ดกับ AI บนมือถือ Android**

[ดาวน์โหลด APK](https://github.com/HaruZaki-Natari/AiChat/releases/latest)
</div>

## มีอะไรบ้าง
- เดิมชื่อ AiChat ใช้แพ็กเกจ `ai.aichats` เดิมและคงชื่อไฟล์ APK เพื่อให้รุ่นเก่าอัปเดตต่อได้
- ดูชื่อ Agent และโมเดลที่บันทึกไว้ใต้ชื่อแชต เปิดหรือปิดที่ Settings → Chat & navigation → Sidebar → Show agent names
- Agent: Antigravity, Claude Code, **OpenCode**, **Codex**, DeepSeek Harness
- ใส่คีย์ AI ของตัวเองได้หลายรูปแบบ (OpenAI / Anthropic / Gemini compatible, OpenRouter, โมเดลในเครื่อง ฯลฯ)
- Terminal Linux, ตัวแก้โค้ด + Git, เบราว์เซอร์, MCP, Plugins, Skills, ธีม

## เริ่มใช้งาน
1. ถ้ามี AiChat อยู่ให้สำรองข้อมูลแล้วอัปเดตทับโดยไม่ถอนแอป หากติดตั้งไม่ผ่านอย่าลบแอปเดิม รุ่นนี้ยังไม่สำรองแชตไป Google Drive สำหรับการติดตั้งใหม่ให้เปิดแอปและรอตั้งค่าสภาพแวดล้อม Linux (ต้องต่ออินเทอร์เน็ต)
2. ไปที่ **Settings → Agents** แล้วเปิด OpenCode หรือ Codex (แอพจะดาวน์โหลดจากผู้พัฒนาตัวนั้น)
3. ล็อกอินหรือใส่ API key ของคุณในหน้าของ Agent

## ข้อจำกัดที่ควรรู้
- แอพเสริม **Termux:X11** (เดสก์ท็อป Linux) และ **Termux:API** ของ AntiGem ใช้กับ Crimson ไม่ได้ เพราะผูกกับชื่อแพ็กเกจและกุญแจของ AntiGem
- ภาษาที่ดาวน์โหลดเพิ่มและคู่มือบางส่วนยังใช้ชื่อ AntiGem
- ปลั๊กอิน, Pet, Mini apps และไฟล์ดาวน์โหลดเสริมบางอย่างยังมาจาก repo ของ AntiGem

## กุญแจเซ็น APK (ตั้งครั้งเดียว)
ใช้ `RELEASE_KEYSTORE_BASE64` เดิมใน **Settings → Secrets and variables → Actions** เท่านั้น ระบบตรวจลายเซ็นเทียบกับรุ่น 2.1.0 ก่อนเผยแพร่
ห้าม commit ไฟล์ keystore ลง repo

## ออกเวอร์ชันใหม่
แก้ `version_code` (เพิ่มขึ้น) และ `version_name` ใน `version.json` แล้ว push ขึ้น `main`

## ที่มาและสัญญาอนุญาต
ต่อยอดจาก [AntiGem](https://github.com/antigem/antigem) โดย Santosh Kurmi ภายใต้ [GPLv3](LICENSE) ดู [NOTICE.md](NOTICE.md)
