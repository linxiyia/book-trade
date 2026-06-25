#!/usr/bin/env python3
"""Seed books, orders, and users on the server."""
import urllib.request, json, os, uuid, struct, zlib, random
from datetime import datetime, timedelta

API = "http://localhost:8080/api"
MYSQL_PWD = "root"

CAT_COLORS = {
    1: (0x43, 0x61, 0xEE), 2: (0xE7, 0x6F, 0x51),
    3: (0x2A, 0x9D, 0x8F), 4: (0x72, 0x09, 0xB7),
    5: (0xF4, 0xA2, 0x61),
}

BOOKS = [
    {"title":"高等数学 第七版 上册","author":"同济大学数学系","isbn":"9787040396638","categoryId":1,"sellingPrice":18.00,"originalPrice":46.00,"location":"北区3号楼","description":"九成新，前两章有少量铅笔笔记。"},
    {"title":"大学英语综合教程4","author":"李荫华","isbn":"9787544620581","categoryId":1,"sellingPrice":12.00,"originalPrice":38.00,"location":"图书馆一楼","description":"有划线笔记，CD光盘还在。"},
    {"title":"概率论与数理统计","author":"盛骤","isbn":"9787040238969","categoryId":1,"sellingPrice":10.00,"originalPrice":35.00,"location":"南区5号楼","description":"保存完好，几乎无笔记。"},
    {"title":"线性代数及其应用","author":"David C. Lay","isbn":"9787111529705","categoryId":1,"sellingPrice":25.00,"originalPrice":59.00,"location":"北区3号楼","description":"英文影印版，九成新无笔记。"},
    {"title":"三体","author":"刘慈欣","isbn":"9787536692930","categoryId":2,"sellingPrice":20.00,"originalPrice":58.00,"location":"东区7号楼","description":"雨果奖获奖作品，书角轻微磨损。"},
    {"title":"百年孤独","author":"加西亚马尔克斯","isbn":"9787544253994","categoryId":2,"sellingPrice":15.00,"originalPrice":39.50,"location":"西区2号楼","description":"魔幻现实主义经典，封面轻微泛黄。"},
    {"title":"平凡的世界","author":"路遥","isbn":"9787530212004","categoryId":2,"sellingPrice":35.00,"originalPrice":108.00,"location":"北区1号楼","description":"茅盾文学奖作品，三册齐全。"},
    {"title":"挪威的森林","author":"村上春树","isbn":"9787532725694","categoryId":2,"sellingPrice":8.00,"originalPrice":30.00,"location":"南区3号楼","description":"村上春树代表作，适合入门读者。"},
    {"title":"考研数学复习全书","author":"李永乐","isbn":"9787515020426","categoryId":3,"sellingPrice":30.00,"originalPrice":79.00,"location":"图书馆自习室","description":"已上岸转手，基础篇做完。"},
    {"title":"考研英语词汇红宝书","author":"考研英语命题组","isbn":"9787568205481","categoryId":3,"sellingPrice":15.00,"originalPrice":49.80,"location":"南区8号楼","description":"单词很全，含记忆曲线表。"},
    {"title":"肖秀荣考研政治1000题","author":"肖秀荣","isbn":"9787515005799","categoryId":3,"sellingPrice":12.00,"originalPrice":42.00,"location":"北区3号楼","description":"选择题部分已做完，分析题全新。"},
    {"title":"计算机二级MS Office","author":"新思路教育","isbn":"9787115548978","categoryId":3,"sellingPrice":8.00,"originalPrice":29.00,"location":"东区1号楼","description":"带光盘，适合备考冲刺。"},
    {"title":"深入理解计算机系统","author":"Randal E. Bryant","isbn":"9787111544937","categoryId":4,"sellingPrice":40.00,"originalPrice":139.00,"location":"计科院楼","description":"程序员必读，仅第3章有标注。"},
    {"title":"算法导论 第三版","author":"Thomas H. Cormen","isbn":"9787111407010","categoryId":4,"sellingPrice":50.00,"originalPrice":128.00,"location":"东区机房","description":"经典算法教材，几乎全新。"},
    {"title":"JavaScript高级程序设计","author":"Matt Frisbie","isbn":"9787115545381","categoryId":4,"sellingPrice":35.00,"originalPrice":99.00,"location":"北区3号楼","description":"前端红宝书，笔记工整清晰。"},
    {"title":"Python编程从入门到实践","author":"Eric Matthes","isbn":"9787115546081","categoryId":4,"sellingPrice":28.00,"originalPrice":89.00,"location":"图书馆一楼","description":"Python入门最佳教材。"},
    {"title":"求购 信号与系统 第二版","author":"Oppenheim","isbn":"9787121195167","categoryId":5,"sellingPrice":30.00,"originalPrice":79.00,"location":"东区6号楼","description":"求购奥本海姆信号与系统。"},
    {"title":"求购 数据库系统概念","author":"Abraham Silberschatz","isbn":"9787111377387","categoryId":5,"sellingPrice":25.00,"originalPrice":69.00,"location":"计科院楼","description":"数据库课急需，成色不限。"},
    {"title":"求购 大学物理 上下册","author":"马文蔚","isbn":"9787040357509","categoryId":5,"sellingPrice":20.00,"originalPrice":56.00,"location":"南区2号楼","description":"大二物理课用，有笔记也无妨。"},
    {"title":"求购 C程序设计语言","author":"Brian W. Kernighan","isbn":"9787111120693","categoryId":5,"sellingPrice":10.00,"originalPrice":30.00,"location":"东区机房","description":"K&R经典，求品相好些的。"},
]

COVER_DIR = "/www/wwwroot/booktrade/backend/uploads/covers"
os.makedirs(COVER_DIR, exist_ok=True)


def create_png(w, h, r, g, b):
    def chunk(chunk_type, data):
        c = chunk_type + data
        return struct.pack('>I', len(data)) + c + struct.pack('>I', zlib.crc32(c) & 0xffffffff)
    raw = b''
    for y in range(h):
        raw += b'\x00'
        for x in range(w):
            raw += bytes([r, g, b])
    return (b'\x89PNG\r\n\x1a\n' +
            chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 2, 0, 0, 0)) +
            chunk(b'IDAT', zlib.compress(raw)) +
            chunk(b'IEND', b''))


def api_call(method, path, token=None, form_data=None):
    url = f"{API}{path}"
    boundary = "----FormBoundary7MA4YWxkTrZu0gW"
    if form_data:
        body = []
        for name, value in form_data.items():
            body.append(f"--{boundary}".encode())
            body.append(f'Content-Disposition: form-data; name="{name}"\r\n'.encode())
            body.append(value.encode() if isinstance(value, str) else value)
        body.append(f"--{boundary}--\r\n".encode())
        data = b"\r\n".join(body)
        req = urllib.request.Request(url, data=data, method=method)
        req.add_header("Content-Type", f"multipart/form-data; boundary={boundary}")
    else:
        data = json.dumps({}).encode() if method in ["POST", "PUT"] else None
        req = urllib.request.Request(url, data=data if data else None, method=method if data else "GET")
        if data:
            req.add_header("Content-Type", "application/json;charset=UTF-8")

    if token:
        req.add_header("Authorization", f"Bearer {token}")

    try:
        resp = urllib.request.urlopen(req, timeout=30)
        return json.loads(resp.read().decode())
    except Exception as e:
        return {"code": 500, "msg": str(e)}


# Step 1: Register users
print("=== Step 1: Users ===")
users = {
    "booklover": {"nickname": "BookLover"},
    "admin": {"nickname": "Admin"},
    "buyer001": {"nickname": "BuyerOne"},
    "buyer002": {"nickname": "BuyerTwo"},
}

tokens = {}
for username, info in users.items():
    resp = api_call("POST", "/auth/register", form_data={
        "username": username, "password": "123456", "nickname": info["nickname"]
    })
    print(f"  Register {username}: {resp.get('msg', resp.get('code'))}")

# Set admin role via mysql
import subprocess
subprocess.run(['mysql', '-uroot', '-proot', 'campus_book_trade',
    '-e', "UPDATE users SET role=1 WHERE username='admin';"], capture_output=True)
print("  Admin role set")

# Login all users
for username in users:
    resp = api_call("POST", "/auth/login", form_data={
        "username": username, "password": "123456"
    })
    if resp.get("code") == 200:
        tokens[username] = resp["data"]["token"]
        print(f"  Login {username}: OK (uid={resp['data']['userInfo']['id']})")

booklover_token = tokens["booklover"]
buyer1_token = tokens["buyer001"]
buyer2_token = tokens["buyer002"]

# Step 2: Create books with cover images
print("\n=== Step 2: Books ===")
book_ids = {}
for i, book in enumerate(BOOKS):
    fn = f"seed_{i+1:02d}.png"
    fp = os.path.join(COVER_DIR, fn)
    r, g, b = CAT_COLORS[book["categoryId"]]
    with open(fp, 'wb') as f:
        f.write(create_png(400, 560, r, g, b))

    with open(fp, 'rb') as f:
        cover_data = f.read()

    form = {}
    for k, v in book.items():
        form[k] = str(v) if isinstance(v, (int, float)) else v
    form["cover"] = cover_data

    resp = api_call("POST", "/books", token=booklover_token, form_data=form)

    # Get the book ID from the response or list
    print(f"  [{i+1:02d}/20] {book['title'][:25]}... {resp.get('msg','?')}")

# Get book IDs
list_resp = api_call("GET", "/books?size=30", token=booklover_token)
if list_resp.get("code") == 200:
    for b in list_resp["data"]["records"]:
        book_ids[b["title"]] = b["id"]
    print(f"\n  Got {len(book_ids)} book IDs")

# Step 3: Create orders with historical dates
print("\n=== Step 3: Orders ===")
import pymysql
conn = pymysql.connect(host='localhost', user='root', password=MYSQL_PWD, database='campus_book_trade', charset='utf8mb4')
cursor = conn.cursor()

# Get book IDs and prices
cursor.execute("SELECT id, title, selling_price FROM books WHERE seller_id = (SELECT id FROM users WHERE username='booklover')")
db_books = {row[1]: (row[0], float(row[2])) for row in cursor.fetchall()}
print(f"  DB books: {len(db_books)}")

# Buyer IDs
cursor.execute("SELECT username, id FROM users WHERE username IN ('buyer001','buyer002')")
buyer_ids = {row[0]: row[1] for row in cursor.fetchall()}
seller_id = None
cursor.execute("SELECT id FROM users WHERE username='booklover'")
row = cursor.fetchone()
if row:
    seller_id = row[0]

if not seller_id or len(db_books) < 5:
    print(f"  ERROR: seller={seller_id}, books={len(db_books)}")
    conn.close()
    exit(1)

# Generate orders: different amounts per month to create a trend curve
monthly_plan = {
    1: {"count": 8, "mult_range": (0.8, 1.2)},
    2: {"count": 5, "mult_range": (0.7, 1.0)},
    3: {"count": 12, "mult_range": (0.9, 1.3)},
    4: {"count": 15, "mult_range": (1.0, 1.5)},
    5: {"count": 10, "mult_range": (0.8, 1.2)},
    6: {"count": 6, "mult_range": (0.7, 1.1)},
}

book_list = list(db_books.values())
total_orders = 0

for month, plan in monthly_plan.items():
    for i in range(plan["count"]):
        book_id, base_price = random.choice(book_list)
        price = round(base_price * random.uniform(*plan["mult_range"]), 2)
        buyer_id = buyer_ids[random.choice(list(buyer_ids.keys()))]
        status = random.choices([1, 2], weights=[0.7, 0.3])[0]
        order_no = uuid.uuid4().hex[:32]
        day = random.randint(1, 27)
        hour = random.randint(8, 22)
        create_time = f"2026-{month:02d}-{day:02d} {hour:02d}:{random.randint(0,59):02d}:{random.randint(0,59):02d}"

        cursor.execute("""
            INSERT INTO orders (order_no, book_id, buyer_id, seller_id, amount, status, remark, create_time, update_time)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s)
        """, (order_no, book_id, buyer_id, seller_id, price, status, "", create_time, create_time))
        total_orders += 1

conn.commit()

# Verify
cursor.execute("SELECT COUNT(*), SUM(amount) FROM orders WHERE status IN (1,2)")
cnt, total = cursor.fetchone()
print(f"\n  Orders created: {cnt}, Total: {float(total or 0):.2f} Yuan")

# Monthly breakdown
cursor.execute("""
    SELECT MONTH(create_time) as m, COUNT(*), SUM(amount)
    FROM orders WHERE status IN (1,2)
    GROUP BY m ORDER BY m
""")
print("  Monthly:")
for row in cursor.fetchall():
    print(f"    2026-{row[0]:02d}: {row[1]} orders, {float(row[2]):.2f} Yuan")

conn.close()
print("\n=== DONE! ===")
