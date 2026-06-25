# -*- coding: utf-8 -*-
"""
Directly seed orders in MySQL with realistic historical dates.
Creates orders spread across Jan 2026 - Jun 2026 with varying amounts
so the stats charts show realistic trends.
"""
import sys, os

if sys.platform == "win32":
    import io as _io
    sys.stdout = _io.TextIOWrapper(sys.stdout.buffer, encoding="utf-8", errors="replace")

try:
    import pymysql
except ImportError:
    import subprocess
    subprocess.check_call([sys.executable, "-m", "pip", "install", "pymysql", "-q"])
    import pymysql

import random
import uuid
from datetime import datetime, timedelta

DB_CONFIG = {
    "host": "localhost",
    "port": 3306,
    "user": "root",
    "password": "root",
    "database": "campus_book_trade",
    "charset": "utf8mb4",
}

# User IDs: booklover=6 (seller), buyer001=7, buyer002=8
SELLER_ID = 6
BUYER_IDS = [7, 8]

# Books from seed: (book_id, title, selling_price)
BOOKS = [
    (5, "高等数学 第七版 上册", 18.00),
    (6, "大学英语综合教程4", 12.00),
    (7, "概率论与数理统计", 10.00),
    (8, "线性代数及其应用", 25.00),
    (9, "三体", 20.00),
    (10, "百年孤独", 15.00),
    (11, "平凡的世界（全三册）", 35.00),
    (12, "挪威的森林", 8.00),
    (13, "考研数学复习全书", 30.00),
    (14, "考研英语词汇红宝书", 15.00),
    (15, "肖秀荣考研政治1000题", 12.00),
    (16, "计算机二级MS Office通关宝典", 8.00),
    (17, "深入理解计算机系统 CSAPP", 40.00),
    (18, "算法导论 第三版", 50.00),
    (19, "JavaScript高级程序设计 第4版", 35.00),
    (20, "Python编程从入门到实践 第3版", 28.00),
    (21, "【求购】信号与系统 第二版", 30.00),
    (22, "【求购】数据库系统概念 第六版", 25.00),
    (23, "【求购】大学物理 上下册", 20.00),
    (24, "【求购】C程序设计语言 第2版", 10.00),
]

def generate_order_no():
    return uuid.uuid4().hex[:32]

def random_date_in_month(year, month):
    """Generate a random datetime within a given month."""
    if month == 12:
        next_month = datetime(year + 1, 1, 1)
    else:
        next_month = datetime(year, month + 1, 1)
    first_day = datetime(year, month, 1)
    # Random date between first day and last day of month
    max_day = min(28, (next_month - first_day).days)  # safe for all months
    day = random.randint(1, max_day)
    hour = random.randint(8, 22)
    minute = random.randint(0, 59)
    second = random.randint(0, 59)
    return datetime(year, month, day, hour, minute, second)

def main():
    conn = pymysql.connect(**DB_CONFIG)
    cursor = conn.cursor()

    # Clear existing orders for clean slate
    cursor.execute("DELETE FROM orders")
    print("Cleared existing orders.\n")

    # Design: orders per month with increasing trend to show a nice curve
    # Jan: moderate, Feb: lower (holiday), Mar: higher, Apr: peak, May: moderate, Jun: current
    monthly_plan = {
        1:  {"count": 8,  "min_price": 8,  "max_price": 50},
        2:  {"count": 5,  "min_price": 8,  "max_price": 30},
        3:  {"count": 12, "min_price": 10, "max_price": 50},
        4:  {"count": 15, "min_price": 8,  "max_price": 50},
        5:  {"count": 10, "min_price": 10, "max_price": 40},
        6:  {"count": 6,  "min_price": 12, "max_price": 35},
    }

    total_orders = 0
    total_amount = 0.0

    print("Creating orders with historical dates...\n")
    print(f"{'Month':<8} {'Orders':<8} {'Total (Yuan)':<15} {'Trend'}")
    print("-" * 55)

    for month in range(1, 7):
        plan = monthly_plan[month]
        count = plan["count"]
        month_total = 0.0

        for i in range(count):
            # Pick a random book from the pool
            book = random.choice(BOOKS)
            book_id, title, price = book

            # Random buyer
            buyer_id = random.choice(BUYER_IDS)

            # Random status: mostly confirmed (1), some completed (2)
            status = random.choices([1, 2], weights=[0.7, 0.3])[0]

            order_no = generate_order_no()
            create_time = random_date_in_month(2026, month)
            update_time = create_time + timedelta(hours=random.randint(1, 48))

            cursor.execute("""
                INSERT INTO orders (order_no, book_id, buyer_id, seller_id, amount, status, remark, create_time, update_time)
                VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s)
            """, (order_no, book_id, buyer_id, SELLER_ID, price, status,
                  f"历史订单 - {title}", create_time, update_time))

            month_total += price
            total_orders += 1
            total_amount += price

        # Show visual bar
        bar = "#" * count
        print(f"{month}月      {count:<8} {month_total:<15.2f} {bar}")

    conn.commit()

    # Also update some books to status=2 (sold) for the completed orders
    cursor.execute("""
        UPDATE books SET status = 2
        WHERE id IN (SELECT DISTINCT book_id FROM orders WHERE status = 2)
        AND seller_id = %s
    """, (SELLER_ID,))
    conn.commit()

    print("-" * 55)
    print(f"\nTotal: {total_orders} orders, {total_amount:.2f} Yuan")
    print(f"Buyer IDs: {BUYER_IDS}, Seller ID: {SELLER_ID}")
    print(f"Months: 2026-01 to 2026-06")
    print(f"Status: 70% confirmed, 30% completed")

    # Verify
    cursor.execute("SELECT COUNT(*), SUM(amount) FROM orders WHERE status IN (1,2)")
    row = cursor.fetchone()
    print(f"\nVerified: {row[0]} orders with total {float(row[1] or 0):.2f} Yuan in stats")

    # Monthly breakdown
    print("\nMonthly breakdown:")
    cursor.execute("""
        SELECT MONTH(create_time) as m, COUNT(*) as cnt, SUM(amount) as total
        FROM orders WHERE status IN (1,2)
        GROUP BY MONTH(create_time) ORDER BY m
    """)
    for row in cursor.fetchall():
        print(f"  2026-{row[0]:02d}: {row[1]} orders, {float(row[2]):.2f} Yuan")

    conn.close()
    print("\nDone! Stats charts should now show realistic data.")

if __name__ == "__main__":
    main()
