# -*- coding: utf-8 -*-
"""
Generate cover images and seed book listings for all categories.
"""
import os, sys

# Fix Windows encoding issue
if sys.platform == "win32":
    import io as _io
    sys.stdout = _io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")
    sys.stderr = _io.TextIOWrapper(sys.stderr.buffer, encoding="utf-8", errors="replace")

try:
    from PIL import Image, ImageDraw, ImageFont
except ImportError:
    import subprocess
    subprocess.check_call([sys.executable, "-m", "pip", "install", "Pillow", "-q"])
    from PIL import Image, ImageDraw, ImageFont

# Configuration
API_BASE = "http://localhost:8080/api"
COVER_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), "uploads", "covers")
TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiI2Iiwicm9sZSI6MCwiaWF0IjoxNzgxNjg0MTAzLCJleHAiOjE3ODIyODg5MDN9.eKhp_USKYpEpRWvw_61Q88XLF2ravlbHXhyxWL6pz4o"

CAT_COLORS = {
    1: ("#4361EE", "#FFFFFF"),
    2: ("#E76F51", "#FFFFFF"),
    3: ("#2A9D8F", "#FFFFFF"),
    4: ("#7209B7", "#FFFFFF"),
    5: ("#F4A261", "#333333"),
}

BOOKS = [
    # Category 1: 教材教辅
    {"title": "高等数学 第七版 上册", "author": "同济大学数学系", "isbn": "9787040396638",
     "categoryId": 1, "sellingPrice": 18.00, "originalPrice": 46.00,
     "location": "北区3号楼", "description": "九成新，前两章有少量铅笔笔记，其余完好。"},
    {"title": "大学英语综合教程4", "author": "李荫华", "isbn": "9787544620581",
     "categoryId": 1, "sellingPrice": 12.00, "originalPrice": 38.00,
     "location": "图书馆一楼", "description": "有划线笔记，但不影响阅读，CD光盘还在。"},
    {"title": "概率论与数理统计", "author": "盛骤", "isbn": "9787040238969",
     "categoryId": 1, "sellingPrice": 10.00, "originalPrice": 35.00,
     "location": "南区5号楼", "description": "保存完好，几乎无笔记，适合预习和复习使用。"},
    {"title": "线性代数及其应用", "author": "David C. Lay", "isbn": "9787111529705",
     "categoryId": 1, "sellingPrice": 25.00, "originalPrice": 59.00,
     "location": "北区3号楼", "description": "英文影印版，适合双语课程，九成新无笔记。"},

    # Category 2: 文学小说
    {"title": "三体", "author": "刘慈欣", "isbn": "9787536692930",
     "categoryId": 2, "sellingPrice": 20.00, "originalPrice": 58.00,
     "location": "东区7号楼", "description": "雨果奖获奖作品，科幻迷必读。书角轻微磨损，整体完好。"},
    {"title": "百年孤独", "author": "加西亚·马尔克斯", "isbn": "9787544253994",
     "categoryId": 2, "sellingPrice": 15.00, "originalPrice": 39.50,
     "location": "西区2号楼", "description": "魔幻现实主义经典，封面轻微泛黄，内页完整。"},
    {"title": "平凡的世界（全三册）", "author": "路遥", "isbn": "9787530212004",
     "categoryId": 2, "sellingPrice": 35.00, "originalPrice": 108.00,
     "location": "北区1号楼", "description": "茅盾文学奖作品，三册齐全，仅第一册有少量折痕。"},
    {"title": "挪威的森林", "author": "村上春树", "isbn": "9787532725694",
     "categoryId": 2, "sellingPrice": 8.00, "originalPrice": 30.00,
     "location": "南区3号楼", "description": "村上春树代表作，适合入门读者。"},

    # Category 3: 考研考证
    {"title": "考研数学复习全书", "author": "李永乐", "isbn": "9787515020426",
     "categoryId": 3, "sellingPrice": 30.00, "originalPrice": 79.00,
     "location": "图书馆自习室", "description": "李永乐经典教材，已上岸转手。基础篇做完，提高篇全新。"},
    {"title": "考研英语词汇红宝书", "author": "考研英语命题组", "isbn": "9787568205481",
     "categoryId": 3, "sellingPrice": 15.00, "originalPrice": 49.80,
     "location": "南区8号楼", "description": "背了三遍的单词书，有点旧但单词很全。"},
    {"title": "肖秀荣考研政治1000题", "author": "肖秀荣", "isbn": "9787515005799",
     "categoryId": 3, "sellingPrice": 12.00, "originalPrice": 42.00,
     "location": "北区3号楼", "description": "选择题部分已做完，分析题全新。"},
    {"title": "计算机二级MS Office通关宝典", "author": "新思路教育", "isbn": "9787115548978",
     "categoryId": 3, "sellingPrice": 8.00, "originalPrice": 29.00,
     "location": "东区1号楼", "description": "带光盘，模拟题做完2套，其余全新。适合备考冲刺。"},

    # Category 4: 计算机编程
    {"title": "深入理解计算机系统 CSAPP", "author": "Randal E. Bryant", "isbn": "9787111544937",
     "categoryId": 4, "sellingPrice": 40.00, "originalPrice": 139.00,
     "location": "计科院楼", "description": "程序员必读。仅第3章有标注，其余全新。"},
    {"title": "算法导论 第三版", "author": "Thomas H. Cormen", "isbn": "9787111407010",
     "categoryId": 4, "sellingPrice": 50.00, "originalPrice": 128.00,
     "location": "东区机房", "description": "经典算法教材，几乎全新，英文不好慎入。"},
    {"title": "JavaScript高级程序设计 第4版", "author": "Matt Frisbie", "isbn": "9787115545381",
     "categoryId": 4, "sellingPrice": 35.00, "originalPrice": 99.00,
     "location": "北区3号楼", "description": "前端红宝书，笔记工整清晰。"},
    {"title": "Python编程从入门到实践 第3版", "author": "Eric Matthes", "isbn": "9787115546081",
     "categoryId": 4, "sellingPrice": 28.00, "originalPrice": 89.00,
     "location": "图书馆一楼", "description": "Python入门最佳教材，代码注释完整。"},

    # Category 5: 求书公告
    {"title": "【求购】信号与系统 第二版", "author": "Oppenheim", "isbn": "9787121195167",
     "categoryId": 5, "sellingPrice": 30.00, "originalPrice": 79.00,
     "location": "东区6号楼", "description": "求购奥本海姆信号与系统，英文版或中译本均可。"},
    {"title": "【求购】数据库系统概念 第六版", "author": "Abraham Silberschatz", "isbn": "9787111377387",
     "categoryId": 5, "sellingPrice": 25.00, "originalPrice": 69.00,
     "location": "计科院楼", "description": "数据库课急需，有闲置的同学请联系，成色不限。"},
    {"title": "【求购】大学物理 上下册", "author": "马文蔚", "isbn": "9787040357509",
     "categoryId": 5, "sellingPrice": 20.00, "originalPrice": 56.00,
     "location": "南区2号楼", "description": "大二物理课用，上下册都要，有笔记也无妨。"},
    {"title": "【求购】C程序设计语言 第2版", "author": "Brian W. Kernighan", "isbn": "9787111120693",
     "categoryId": 5, "sellingPrice": 10.00, "originalPrice": 30.00,
     "location": "东区机房", "description": "K&R经典，求品相好些的，封面无破损即可。"},
]


def generate_cover(title, filename, category_id):
    """Generate a simple cover image with book title."""
    width, height = 400, 560
    bg_color, text_color = CAT_COLORS.get(category_id, ("#333333", "#FFFFFF"))

    img = Image.new("RGB", (width, height), bg_color)
    draw = ImageDraw.Draw(img)

    # Try to find a Chinese-supporting font
    font_paths = [
        "C:/Windows/Fonts/simhei.ttf",
        "C:/Windows/Fonts/msyh.ttc",
        "C:/Windows/Fonts/simsun.ttc",
        "C:/Windows/Fonts/micross.ttf",
    ]
    font = None
    for fp in font_paths:
        if os.path.exists(fp):
            try:
                font = ImageFont.truetype(fp, 28)
                break
            except Exception:
                continue

    if font is None:
        font = ImageFont.load_default()

    # Decoration line at top
    draw.rectangle([0, 0, width, 6], fill="#FFFFFF40")

    # Word-wrap the title
    lines = []
    current_line = ""
    for char in title:
        test = current_line + char
        try:
            bbox = draw.textbbox((0, 0), test, font=font)
            w = bbox[2] - bbox[0]
        except Exception:
            w = len(test) * 20
        if w > width - 40:
            lines.append(current_line)
            current_line = char
        else:
            current_line = test
    if current_line:
        lines.append(current_line)

    try:
        bbox = draw.textbbox((0, 0), "试验", font=font)
        line_h = bbox[3] - bbox[1] + 8
    except Exception:
        line_h = 36

    total_h = len(lines) * line_h
    start_y = (height - total_h) // 2

    for i, line in enumerate(lines):
        try:
            bbox = draw.textbbox((0, 0), line, font=font)
            text_w = bbox[2] - bbox[0]
        except Exception:
            text_w = len(line) * 18
        x = (width - text_w) // 2
        y = start_y + i * line_h
        draw.text((x, y), line, fill=text_color, font=font)

    # Category tag at bottom
    small_font = None
    for fp in font_paths:
        if os.path.exists(fp):
            try:
                small_font = ImageFont.truetype(fp, 16)
                break
            except Exception:
                continue
    if small_font is None:
        small_font = font

    cat_names = {1: "JiaoCai JiaoFu", 2: "WenXue XiaoShuo", 3: "KaoYan KaoZheng", 4: "JiSuanJi BianCheng", 5: "QiuShu GongGao"}
    cat = cat_names.get(category_id, "Book")
    tag = f"Campus Book Trade - {cat}"
    try:
        tbbox = draw.textbbox((0, 0), tag, font=small_font)
        tw = tbbox[2] - tbbox[0]
    except Exception:
        tw = len(tag) * 10
    draw.text(((width - tw) // 2, height - 50), tag, fill=text_color + "AA", font=small_font)

    os.makedirs(COVER_DIR, exist_ok=True)
    filepath = os.path.join(COVER_DIR, filename)
    img.save(filepath, "PNG")
    return filepath


def create_book(book, cover_path=None):
    """Create a book via API using urllib (no curl dependency)."""
    import urllib.request
    import urllib.error

    boundary = "----FormBoundary7MA4YWxkTrZu0gW"
    body = []

    fields = [
        ("title", book["title"]),
        ("author", book["author"]),
        ("isbn", book["isbn"]),
        ("categoryId", str(book["categoryId"])),
        ("sellingPrice", str(book["sellingPrice"])),
        ("originalPrice", str(book["originalPrice"])),
        ("location", book["location"]),
        ("description", book["description"]),
    ]

    for name, value in fields:
        body.append(f"--{boundary}".encode("utf-8"))
        body.append(f'Content-Disposition: form-data; name="{name}"\r\n'.encode("utf-8"))
        body.append(value.encode("utf-8"))

    # Add cover image if present
    if cover_path and os.path.exists(cover_path):
        body.append(f"--{boundary}".encode("utf-8"))
        body.append(f'Content-Disposition: form-data; name="cover"; filename="{os.path.basename(cover_path)}"'.encode("utf-8"))
        body.append(b"Content-Type: image/png\r\n")
        with open(cover_path, "rb") as f:
            body.append(f.read())

    body.append(f"--{boundary}--\r\n".encode("utf-8"))
    data = b"\r\n".join(body)

    req = urllib.request.Request(
        f"{API_BASE}/books",
        data=data,
        headers={
            "Authorization": f"Bearer {TOKEN}",
            "Content-Type": f"multipart/form-data; boundary={boundary}",
        },
        method="POST",
    )

    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            return resp.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        return f"HTTP {e.code}: {e.read().decode('utf-8', errors='replace')}"


def main():
    print("=" * 60)
    print("  Campus Book Trade - Seed Book Data")
    print("=" * 60)
    print(f"\nGenerating {len(BOOKS)} books across 5 categories...\n")

    for i, book in enumerate(BOOKS):
        cat_id = book["categoryId"]
        cat_names = {1: "JiaoCai JiaoFu", 2: "WenXue XiaoShuo", 3: "KaoYan KaoZheng",
                     4: "JiSuanJi BianCheng", 5: "QiuShu GongGao"}
        cat = cat_names.get(cat_id, "Other")

        safe_title = book["title"].replace("/", "_").replace("\\", "_")[:30]
        safe_title = safe_title.replace("[", "").replace("]", "").replace(" ", "_")
        filename = f"seed_{i+1:02d}.png"

        print(f"[{i+1:02d}/{len(BOOKS)}] Cat{cat_id}:{cat} | {book['title'][:30]}")

        # Generate cover
        try:
            cover_path = generate_cover(book["title"], filename, cat_id)
            print(f"      Cover OK: {filename}")
        except Exception as e:
            print(f"      Cover FAIL: {e}")
            cover_path = None

        # Create book
        try:
            resp = create_book(book, cover_path)
            print(f"      API: {resp[:80]}")
        except Exception as e:
            print(f"      API FAIL: {e}")

        print()

    print("=" * 60)
    print("  Done! All books created for user 'booklover'.")
    print("=" * 60)


if __name__ == "__main__":
    main()
