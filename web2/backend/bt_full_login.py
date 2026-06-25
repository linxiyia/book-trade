"""
Full Baota panel login - handles RSA encryption and session properly.
"""
import urllib.request
import urllib.parse
import urllib.error
import http.cookiejar
import json
import re
import hashlib
import ssl
import base64
import os
from Crypto.PublicKey import RSA
from Crypto.Cipher import PKCS1_v1_5

ssl._create_default_https_context = ssl._create_unverified_context

BT_URL = "http://120.79.23.209:8888"
USERNAME = "f54e563b"
PASSWORD = "2cad293a0894"

cj = http.cookiejar.CookieJar()
opener = urllib.request.build_opener(
    urllib.request.HTTPCookieProcessor(cj),
    urllib.request.HTTPRedirectHandler()
)

def http_get(url):
    req = urllib.request.Request(url)
    req.add_header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
    resp = opener.open(req, timeout=15)
    return resp.read().decode("utf-8", errors="ignore"), resp.getcode()

def http_post(url, data_dict):
    data = urllib.parse.urlencode(data_dict).encode()
    req = urllib.request.Request(url, data=data)
    req.add_header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
    req.add_header("Content-Type", "application/x-www-form-urlencoded")
    req.add_header("X-Requested-With", "XMLHttpRequest")
    req.add_header("Referer", f"{BT_URL}/login")
    try:
        resp = opener.open(req, timeout=15)
        return json.loads(resp.read().decode("utf-8")), resp.getcode()
    except urllib.error.HTTPError as e:
        return json.loads(e.read().decode("utf-8")), e.code

def rsa_encrypt(data_str, public_key_pem):
    key = RSA.import_key(public_key_pem)
    cipher = PKCS1_v1_5.new(key)
    encrypted = cipher.encrypt(data_str.encode())
    return base64.b64encode(encrypted).decode()

# Step 1: GET login page (first request - no cookies)
print("Step 1: Getting login page...")
html, code = http_get(f"{BT_URL}/login")
print(f"  GET /login => {code}, size={len(html)}")

# Dump HTML for debugging
with open('C:/Users/32731/Desktop/web2/backend/bt_login.html', 'w', encoding='utf-8') as f:
    f.write(html)
print(f"  Saved HTML to /tmp/bt_login.html")

# Step 2: Find encryption key and token
encryption_key = None
login_token = None

# Search in inline scripts
scripts = re.findall(r'<script[^>]*>(.*?)</script>', html, re.DOTALL)
print(f"  Found {len(scripts)} inline scripts")
for i, script in enumerate(scripts):
    if 'vite_public' in script or 'encryption' in script.lower():
        print(f"  Script #{i} contains vite_public/encryption, length={len(script)}")
        # Try multiple patterns
        for pat in [
            r'encryption["\']?\s*[:=]\s*["\']([^"\']{50,})["\']',
            r'public_encryption["\']?\s*[:=]\s*["\']([^"\']{50,})["\']',
        ]:
            m = re.search(pat, script)
            if m:
                encryption_key = m.group(1)
                print(f"  Found encryption key: {encryption_key[:50]}...")

        for pat in [
            r'login_token["\']?\s*[:=]\s*["\']([^"\']{5,50})["\']',
        ]:
            m = re.search(pat, script)
            if m:
                login_token = m.group(1)
                print(f"  Found login token: {login_token}")

# If not found in inline scripts, search whole HTML
if not encryption_key:
    print("  Searching whole HTML...")
    for pat in [r'encryption["\']?\s*[:=]\s*["\']([^"\']{50,})["\']',
                r'public_encryption["\']?\s*[:=]\s*["\']([^"\']{50,})["\']']:
        m = re.search(pat, html)
        if m:
            encryption_key = m.group(1)
            print(f"  Found in HTML: {encryption_key[:50]}...")
            break
    for pat in [r'login_token["\']?\s*[:=]\s*["\']([^"\']{5,50})["\']']:
        m = re.search(pat, html)
        if m:
            login_token = m.group(1)
            print(f"  Found token in HTML: {login_token}")
            break

if not encryption_key or not login_token:
    print("ERROR: Could not find credentials")
    print("Checking for JSON config...")
    # Maybe it's in a JSON blob
    json_match = re.findall(r'\{[^}]*"encryption"[^}]*\}', html)
    for j in json_match:
        print(f"  JSON candidate: {j[:200]}")
    exit(1)

# Format PEM key - remove any existing PEM headers first
encryption_key = encryption_key.replace("-----BEGIN PUBLIC KEY-----", "").replace("-----END PUBLIC KEY-----", "").strip()
encryption_key = "-----BEGIN PUBLIC KEY-----\n" + encryption_key + "\n-----END PUBLIC KEY-----"
print(f"  PEM key length: {len(encryption_key)}")

# Step 3: Encrypt and login
print("\nStep 3: Encrypting and logging in...")

# Debug: check MD5
pwd_md5_once = hashlib.md5(PASSWORD.encode()).hexdigest()
pwd_md5_twice = hashlib.md5(pwd_md5_once.encode()).hexdigest()
print(f"  PWD MD5: {pwd_md5_once}")
print(f"  PWD MD5x2: {pwd_md5_twice}")

user_concat = USERNAME + login_token
user_md5_once = hashlib.md5(user_concat.encode()).hexdigest()
user_md5_twice = hashlib.md5(user_md5_once.encode()).hexdigest()
print(f"  User+Token: {user_concat[:40]}...")
print(f"  User MD5: {user_md5_once}")
print(f"  User MD5x2: {user_md5_twice}")

enc_pwd = rsa_encrypt(pwd_md5_twice, encryption_key)
enc_user = rsa_encrypt(user_md5_twice, encryption_key)
print(f"  Enc pwd len: {len(enc_pwd)}, first 40: {enc_pwd[:40]}...")
print(f"  Enc user len: {len(enc_user)}, first 40: {enc_user[:40]}...")

# URL encode the encrypted values
enc_pwd_encoded = urllib.parse.quote(enc_pwd)
enc_user_encoded = urllib.parse.quote(enc_user)

resp, code = http_post(f"{BT_URL}/login", {
    "username": enc_user_encoded,
    "password": enc_pwd_encoded,
})
print(f"  Response: {json.dumps(resp, ensure_ascii=False)}")

if resp.get("status") == True:
    print("\n*** LOGIN SUCCESS! ***")
    # Save cookies
    cookie_str = "; ".join([f"{c.name}={c.value}" for c in cj])
    print(f"  Session cookie: {cookie_str[:80]}...")

    # Step 4: Test authenticated API
    print("\nStep 4: Testing API access...")
    # Get site list
    test, _ = http_get(f"{BT_URL}/data?action=getData&table=sites")
    print(f"  Sites API: {str(test)[:200]}")

    # Get SSH key list
    test, _ = http_get(f"{BT_URL}/data?action=getData&table=ssh")
    print(f"  SSH API: {str(test)[:200]}")

else:
    print(f"\nLogin failed: {resp.get('msg', 'unknown')}")
    # Try with safe_mode
    print("Trying with safe_mode...")
    resp, code = http_post(f"{BT_URL}/login", {
        "username": enc_user,
        "password": enc_pwd,
        "safe_mode": "1",
    })
    print(f"  Response: {json.dumps(resp, ensure_ascii=False)}")
