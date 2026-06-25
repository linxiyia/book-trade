"""
Baota panel login with proper RSA encryption.
Login formula:
  password = RSA(MD5(MD5(password)))
  username = RSA(MD5(MD5(username + login_token)))
"""
import urllib.request
import urllib.error
import http.cookiejar
import json
import re
import hashlib
import ssl
import base64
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
    req.add_header("User-Agent", "Mozilla/5.0")
    resp = opener.open(req, timeout=15)
    return resp.read().decode("utf-8", errors="ignore")

def http_post(url, data):
    if isinstance(data, dict):
        data = urllib.parse.urlencode(data).encode()
    elif isinstance(data, str):
        data = data.encode()
    req = urllib.request.Request(url, data=data)
    req.add_header("User-Agent", "Mozilla/5.0")
    req.add_header("Content-Type", "application/x-www-form-urlencoded")
    req.add_header("X-Requested-With", "XMLHttpRequest")
    req.add_header("Referer", f"{BT_URL}/login")
    try:
        resp = opener.open(req, timeout=15)
        return json.loads(resp.read().decode("utf-8")), resp.getcode()
    except urllib.error.HTTPError as e:
        return json.loads(e.read().decode("utf-8")), e.code
    except Exception as ex:
        return {"msg": str(ex), "status": False}, 500

def rsa_encrypt(data_str, public_key_pem):
    """Encrypt with RSA public key (PKCS1 v1.5 padding)"""
    key = RSA.import_key(public_key_pem)
    cipher = PKCS1_v1_5.new(key)
    encrypted = cipher.encrypt(data_str.encode())
    return base64.b64encode(encrypted).decode()

# Step 1: Get fresh login page with token
print("Step 1: Getting login page...")
html = http_get(f"{BT_URL}/login")

# Extract RSA public key, login token, and session
# Look in inline scripts first (where bt_login.py found them)
scripts = re.findall(r'<script[^>]*>(.*?)</script>', html, re.DOTALL)
enc_match = None
token_match = None
for script in scripts:
    if 'vite_public_encryption' in script or 'vite_public_login_token' in script:
        enc_match = re.search(r'encryption["\']?\s*[:=]\s*["\']([^"\']{50,})["\']', script)
        token_match = re.search(r'login_token["\']?\s*[:=]\s*["\']([^"\']{5,50})["\']', script)
        if enc_match and token_match:
            break
# Fallback: search whole HTML
if not enc_match:
    enc_match = re.search(r'encryption["\']\s*[:=]\s*["\']([^"\']{50,})["\']', html)
    token_match = re.search(r'login_token["\']\s*[:=]\s*["\']([^"\']{5,50})["\']', html)

if enc_match:
    public_key = enc_match.group(1)
    print(f"  Got public key ({len(public_key)} chars)")
else:
    print("  ERROR: Could not find public key")
    exit(1)

if token_match:
    login_token = token_match.group(1)
    print(f"  Got login token: {login_token}")
else:
    print("  ERROR: Could not find login token")
    exit(1)

# Add proper PEM headers if not present
if "-----BEGIN" not in public_key:
    public_key = "-----BEGIN PUBLIC KEY-----\n" + public_key + "\n-----END PUBLIC KEY-----"

# Step 2: Encrypt credentials
print("\nStep 2: Encrypting credentials...")

# Password: RSA(MD5(MD5(password)))
pwd_md5_once = hashlib.md5(PASSWORD.encode()).hexdigest()
pwd_md5_twice = hashlib.md5(pwd_md5_once.encode()).hexdigest()
encrypted_pwd = rsa_encrypt(pwd_md5_twice, public_key)
print(f"  Password: MD5(MD5(pwd)) = {pwd_md5_twice}")
print(f"  Encrypted: {encrypted_pwd[:50]}...")

# Username: RSA(MD5(MD5(username + login_token)))
user_with_token = USERNAME + login_token
user_md5_once = hashlib.md5(user_with_token.encode()).hexdigest()
user_md5_twice = hashlib.md5(user_md5_once.encode()).hexdigest()
encrypted_user = rsa_encrypt(user_md5_twice, public_key)
print(f"  Username: MD5(MD5(user+token)) = {user_md5_twice}")
print(f"  Encrypted: {encrypted_user[:50]}...")

# Step 3: Login
print("\nStep 3: Submitting login...")
resp, code = http_post(f"{BT_URL}/login", {
    "username": encrypted_user,
    "password": encrypted_pwd,
})

print(f"  Response: {json.dumps(resp, ensure_ascii=False)}")

if resp.get("status") == True or resp.get("msg", "").find("成功") > -1:
    print("\n  LOGIN SUCCESS!")
    # Save cookies for later use
    print(f"  Cookies: {[f'{c.name}={c.value}' for c in cj]}")
else:
    print(f"\n  Login failed: {resp.get('msg', 'Unknown error')}")
    # Check if safe_mode is needed
    print("  Trying with safe_mode=1...")
    resp, code = http_post(f"{BT_URL}/login", {
        "username": encrypted_user,
        "password": encrypted_pwd,
        "safe_mode": "1",
    })
    print(f"  Response: {json.dumps(resp, ensure_ascii=False)}")
